# Enough website

Free static landing page for Enough. No framework, no package install, no paid services.

## Preview locally

From the repository root:

```powershell
python -m http.server 4173 --directory web
```

Then open <http://localhost:4173>.

## Deploy to Vercel

- Import the GitHub repository into Vercel.
- Framework preset: **Other**.
- Root directory: repository root.
- Build command: leave empty.
- Output directory: `web`.

The root `vercel.json` already sets this output directory and adds basic security headers.

Use the free `*.vercel.app` domain first. A custom domain is optional and costs money.
