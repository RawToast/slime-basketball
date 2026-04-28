# AGENTS.md — stiligame

Canvas port of **Slime Dunk Basketball** (original Java applet `SlimeDB`). Use decompiled Java + notes as the source of truth for behavior.

## Run

- `bun install` (if deps are added later; core uses Bun only)
- `bun run dev` — http://localhost:3000 (see `src/main.ts` for port)
- `bunx tsc --noEmit` — typecheck

## Layout

| Path | Role |
|------|------|
| `src/main.ts` | `Bun.serve`, HTML route |
| `src/client.ts` | Canvas, input, resize, RAF menu redraw |
| `src/game/slime-game.ts` | Game state, physics, AI, `runMatch()` loop |
| `src/game/slime-data.ts` | Team names + jersey colors |
| `src/game/index.ts` | Re-exports |
| `index.html` | Entry; script → `./src/client.ts` |

## Reference (do not “simplify” without checking)

- `reference/decompiled/SlimeDB.java` — CFR output
- `reference/NOTES.md` — constants, coords, scoring, AI map
- `reference/BEHAVIOR_SPEC.md` — verification checklist
- `reference/applet/SlimeDB.class` — recovered bytecode

## Conventions

- Logical resolution **600×300**; physics use **0–1000** world units (see `NOTES.md`).
- Prefer **Bun** for run/build; no Vite.
- Original authors / site: see title-screen credit and slimegames.co.uk; respect copyright if redistributing.

## Controls (browser)

- **P1:** A/D move, W jump, S grab, X shoot  
- **P2:** arrows + Down grab, M shoot (human only when not Practice AI)  
- Menu: **S/W** P1 colors, **K/I** or arrows P2 colors, **6** super slime  
- In play: **B** toggles full-frame clear (double-buffer style)
