package com.aibusinessengine.knowledge.graph;

import com.aibusinessengine.knowledge.domain.BusinessKnowledgeItemEntity;
import com.aibusinessengine.knowledge.domain.BusinessKnowledgeVersionEntity;
import com.aibusinessengine.knowledge.domain.KnowledgeItemType;
import com.aibusinessengine.knowledge.repository.BusinessKnowledgeItemRepository;
import com.aibusinessengine.safeexecution.SafeExecutionPlanRepository;
import com.aibusinessengine.safeexecution.SafeExecutionStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class KnowledgeGraphService {
    private final KnowledgeGraphNodeRepository nodeRepository;
    private final KnowledgeGraphEdgeRepository edgeRepository;
    private final BusinessKnowledgeItemRepository itemRepository;
    private final SafeExecutionPlanRepository planRepository;

    public KnowledgeGraphService(KnowledgeGraphNodeRepository nodeRepository,
                                 KnowledgeGraphEdgeRepository edgeRepository,
                                 BusinessKnowledgeItemRepository itemRepository,
                                 SafeExecutionPlanRepository planRepository) {
        this.nodeRepository = nodeRepository;
        this.edgeRepository = edgeRepository;
        this.itemRepository = itemRepository;
        this.planRepository = planRepository;
    }

    @Transactional
    public void syncPublishedVersion(BusinessKnowledgeVersionEntity version) {
        var capabilityNode = ensureNode(
                "capability:" + version.getCapability(),
                KnowledgeGraphNodeType.CAPABILITY,
                version.getCapability(), version.getCapability(), null, null);

        var versionNode = ensureNode(
                "knowledge-version:" + version.getCapability() + ":" + version.getVersion(),
                KnowledgeGraphNodeType.KNOWLEDGE_VERSION,
                version.getCapability() + " v" + version.getVersion(), version.getCapability(), version.getId(), version.getVersion());
        ensureEdge(capabilityNode, versionNode, KnowledgeGraphRelation.HAS_VERSION, "Capability version published");

        var sourceNode = ensureNode(
                "source:" + version.getCapability() + ":" + version.getChecksumSha256(),
                KnowledgeGraphNodeType.SOURCE,
                version.getSourceName(), version.getCapability(), version.getId(), version.getVersion());
        ensureEdge(versionNode, sourceNode, KnowledgeGraphRelation.DERIVED_FROM, "Published knowledge version derived from this source");

        var items = itemRepository.findBySourceVersionId(version.getId());
        var byType = new EnumMap<KnowledgeItemType, List<KnowledgeGraphNodeEntity>>(KnowledgeItemType.class);
        for (BusinessKnowledgeItemEntity item : items) {
            var node = ensureNode(
                    "knowledge-item:" + version.getCapability() + ":" + version.getVersion() + ":" + item.getItemType() + ":" + item.getItemKey(),
                    KnowledgeGraphNodeType.KNOWLEDGE_ITEM,
                    item.getTitle(), item.getCapability(), item.getId(), item.getKnowledgeVersion());
            ensureEdge(versionNode, node, KnowledgeGraphRelation.CONTAINS, "Knowledge version contains this published item");
            byType.computeIfAbsent(item.getItemType(), ignored -> new ArrayList<>()).add(node);
        }

        var algorithms = byType.getOrDefault(KnowledgeItemType.ALGORITHM, List.of());
        var governedTypes = List.of(KnowledgeItemType.RULE, KnowledgeItemType.CONSTRAINT, KnowledgeItemType.EXCEPTION,
                KnowledgeItemType.MATCHING_PRIORITY, KnowledgeItemType.EXPERT_GUIDANCE);
        for (var algorithm : algorithms) {
            for (var type : governedTypes) {
                for (var item : byType.getOrDefault(type, List.of())) {
                    ensureEdge(algorithm, item, KnowledgeGraphRelation.GOVERNS,
                            "Algorithm governs an applicable business knowledge element");
                }
            }
            for (var example : byType.getOrDefault(KnowledgeItemType.EXAMPLE, List.of())) {
                ensureEdge(algorithm, example, KnowledgeGraphRelation.ILLUSTRATED_BY,
                        "Worked example illustrates the algorithm");
            }
        }

        for (var rule : byType.getOrDefault(KnowledgeItemType.RULE, List.of())) {
            for (var example : byType.getOrDefault(KnowledgeItemType.EXAMPLE, List.of())) {
                ensureEdge(rule, example, KnowledgeGraphRelation.ILLUSTRATED_BY,
                        "Worked example helps validate the rule");
            }
        }
    }

    @Transactional
    public GraphEdgeResponse addDependency(String fromNodeKey, String toNodeKey,
                                            KnowledgeGraphRelation relation, String rationale) {
        var from = requireNode(fromNodeKey);
        var to = requireNode(toNodeKey);
        var edge = ensureEdge(from, to, relation, rationale);
        return edgeResponse(edge, from, to);
    }

    public GraphSnapshot graphForCapability(String capability) {
        var nodes = nodeRepository.findByCapabilityOrderByNodeTypeAscIdAsc(capability);
        var ids = nodes.stream().map(KnowledgeGraphNodeEntity::getId).collect(java.util.stream.Collectors.toSet());
        var edges = edgeRepository.findAll().stream()
                .filter(edge -> ids.contains(edge.getFromNodeId()) && ids.contains(edge.getToNodeId()))
                .map(edge -> {
                    var from = nodeById(nodes, edge.getFromNodeId());
                    var to = nodeById(nodes, edge.getToNodeId());
                    return edgeResponse(edge, from, to);
                }).toList();
        return new GraphSnapshot(capability, nodes.stream().map(this::nodeResponse).toList(), edges);
    }

    public ImpactAnalysis impact(String nodeKey, int maxDepth) {
        int depthLimit = Math.max(1, Math.min(maxDepth, 6));
        var start = requireNode(nodeKey);
        var queue = new ArrayDeque<QueueItem>();
        var visited = new HashMap<Long, Integer>();
        queue.add(new QueueItem(start.getId(), 0));
        visited.put(start.getId(), 0);
        var traces = new ArrayList<ImpactTrace>();

        while (!queue.isEmpty()) {
            var current = queue.removeFirst();
            if (current.depth() >= depthLimit) continue;
            for (var edge : edgeRepository.findByFromNodeIdOrToNodeId(current.nodeId(), current.nodeId())) {
                long nextId = edge.getFromNodeId().equals(current.nodeId()) ? edge.getToNodeId() : edge.getFromNodeId();
                int nextDepth = current.depth() + 1;
                if (visited.containsKey(nextId) && visited.get(nextId) <= nextDepth) continue;
                visited.put(nextId, nextDepth);
                queue.addLast(new QueueItem(nextId, nextDepth));
                var nextNode = nodeRepository.findById(nextId).orElse(null);
                if (nextNode != null) {
                    traces.add(new ImpactTrace(nextNode.getNaturalKey(), nextNode.getNodeType().name(), nextNode.getLabel(), nextDepth,
                            edge.getRelation().name(), edge.getRationale()));
                }
            }
        }

        var impactedCapabilitySet = new LinkedHashSet<String>();
        if (start.getNodeType() == KnowledgeGraphNodeType.CAPABILITY) {
            impactedCapabilitySet.add(start.getNaturalKey());
        }
        traces.stream()
                .filter(t -> "CAPABILITY".equals(t.nodeType()))
                .map(ImpactTrace::nodeKey)
                .forEach(impactedCapabilitySet::add);
        var impactedCapabilities = List.copyOf(impactedCapabilitySet);

        var plans = new ArrayList<ExecutionImpact>();
        for (String capability : impactedCapabilities) {
            planRepository.findByCapabilityAndStatusIn(capability,
                    List.of(SafeExecutionStatus.PENDING_APPROVAL, SafeExecutionStatus.APPROVED))
                    .forEach(plan -> plans.add(new ExecutionImpact(plan.getId(), plan.getCapability(), plan.getStatus().name(),
                            plan.getKnowledgeVersion(), plan.getIdempotencyKey())));
        }
        return new ImpactAnalysis(nodeKey, depthLimit, traces, impactedCapabilities, plans);
    }

    private KnowledgeGraphNodeEntity ensureNode(String naturalKey, KnowledgeGraphNodeType type, String label,
                                                String capability, Long referenceId, String version) {
        return nodeRepository.findByNaturalKey(naturalKey)
                .orElseGet(() -> nodeRepository.save(KnowledgeGraphNodeEntity.of(naturalKey, type, label, capability, referenceId, version)));
    }

    private KnowledgeGraphEdgeEntity ensureEdge(KnowledgeGraphNodeEntity from,
                                                 KnowledgeGraphNodeEntity to,
                                                 KnowledgeGraphRelation relation,
                                                 String rationale) {
        return edgeRepository.findByFromNodeIdAndToNodeIdAndRelation(from.getId(), to.getId(), relation)
                .orElseGet(() -> edgeRepository.save(KnowledgeGraphEdgeEntity.of(from.getId(), to.getId(), relation, rationale)));
    }

    private KnowledgeGraphNodeEntity requireNode(String naturalKey) {
        return nodeRepository.findByNaturalKey(naturalKey)
                .orElseThrow(() -> new IllegalArgumentException("Knowledge graph node not found: " + naturalKey));
    }

    private KnowledgeGraphNodeEntity nodeById(List<KnowledgeGraphNodeEntity> nodes, Long id) {
        return nodes.stream().filter(n -> n.getId().equals(id)).findFirst().orElseThrow();
    }

    private GraphNodeResponse nodeResponse(KnowledgeGraphNodeEntity node) {
        return new GraphNodeResponse(node.getNaturalKey(), node.getNodeType().name(), node.getLabel(), node.getCapability(),
                node.getReferenceId(), node.getKnowledgeVersion());
    }

    private GraphEdgeResponse edgeResponse(KnowledgeGraphEdgeEntity edge,
                                            KnowledgeGraphNodeEntity from,
                                            KnowledgeGraphNodeEntity to) {
        return new GraphEdgeResponse(from.getNaturalKey(), to.getNaturalKey(), edge.getRelation().name(), edge.getRationale());
    }

    public record GraphSnapshot(String capability, List<GraphNodeResponse> nodes, List<GraphEdgeResponse> edges) {}

    public record GraphNodeResponse(String nodeKey, String nodeType, String label, String capability,
                                    Long referenceId, String knowledgeVersion) {}

    public record GraphEdgeResponse(String fromNode, String toNode, String relation, String rationale) {}

    public record ImpactAnalysis(String nodeKey, int maxDepth, List<ImpactTrace> impactedNodes,
                                 List<String> impactedCapabilities, List<ExecutionImpact> impactedExecutionPlans) {}

    public record ImpactTrace(String nodeKey, String nodeType, String label, int distance, String relation, String rationale) {}

    public record ExecutionImpact(long planId, String capability, String status, String knowledgeVersion,
                                  String idempotencyKey) {}

    private record QueueItem(long nodeId, int depth) {}
}
