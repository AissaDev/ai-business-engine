#!/usr/bin/env bash
set -euo pipefail
MODEL="${OLLAMA_MODEL:-qwen3:8b}"
ollama serve &
sleep 2
ollama pull "$MODEL"
wait
