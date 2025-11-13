# Dev Container

This workspace includes a dev container configuration to simplify running and testing the stack in GitHub Codespaces or locally with Dev Containers.

What it does
- Forwards key service ports automatically: 8765 (gateway), 8100, 8000, 8120, 8761.
- Sets ports visibility to public by default (Codespaces honors this; local Dev Containers ignore it).
- Opens the gateway port in the browser when it auto-forwards.

Getting started
- Open the repository in GitHub Codespaces (recommended) or locally with the Dev Containers extension.
- If prompted, rebuild the container. You can also trigger manually:
  - Codespaces: Command Palette → Codespaces: Rebuild Container
  - Local: Command Palette → Dev Containers: Rebuild Container

Notes
- Do not put secrets in the repo. Configure `PHASETWO_GATEWAY_CLIENT_SECRET` as a Codespaces Secret, or locally in a `.env` (gitignored) if needed for `docker compose`.
- Bring services up with:

$ docker compose up -d --build

- Gateway URL in Codespaces (port 8765):
  https://<your-codespace>.app.github.dev
