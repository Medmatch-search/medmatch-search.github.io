# MedMatch

A free bilingual (English/French) website to search a medicine by brand name or active ingredients (one or several) and find products with the same ingredients in Canada, the United States, France, the European Union and Morocco.

- The site is one file, `index.html`, served by GitHub Pages.
- Data lives in a Supabase database and is read with a public, read-only key.
- `.github/workflows/keep-database-awake.yml` runs a small search every 2 days so the free database does not pause.

Not medical advice. Data sources and licences are listed at the bottom of the site.
