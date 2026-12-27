# SEO and search visibility

## Implemented baseline

- French document language and a concise, product-focused page title.
- Meta description, index/follow directive and theme color.
- Open Graph and Twitter summary metadata for link previews.
- Schema.org `SoftwareApplication` JSON-LD using only project facts currently established.
- Vite-served `robots.txt` allowing public crawling.
- README introduction expanded with accurate product terminology in English and French.

## Production launch checklist

1. Choose and publish the canonical production hostname.
2. Add a canonical URL and matching `og:url` once the hostname is stable.
3. Generate `sitemap.xml` from the real public route inventory; do not publish placeholder URLs.
4. Add the sitemap URL to `robots.txt` and submit it in Google Search Console and Bing Webmaster Tools.
5. Verify the deployed page returns HTTP 200, metadata is present in the initial HTML, and the production host is crawlable.
6. Test JSON-LD with Schema.org Validator and rich-result tooling where applicable.
7. Add route-specific titles and descriptions for genuinely distinct public pages.
8. Measure impressions, clicks, indexed URLs and Core Web Vitals before prioritizing further changes.

## Known limitation

The frontend is a Vite/React single-page application. Metadata in `index.html` provides a crawlable baseline, but it does not replace server-side rendering or prerendering for route-specific SEO. Consider prerendering/SSR only after the public route inventory and hosting environment are known.

## Accuracy policy

Do not claim production availability, customer adoption, certifications, benchmarks or capabilities that have not been verified. Do not invent a canonical domain, sitemap URL, ratings or review markup.
