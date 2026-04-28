# SlimeDB decompilation index

**Source:** CFR 0.152 on [`SlimeDB.class`](../applet/SlimeDB.class); output: [`SlimeDB.java`](./decompiled/SlimeDB.java).

## Entry and lifecycle

- **Class:** `SlimeDB` extends `java.applet.Applet`, implements `Runnable`.
- **Thread:** `gameThread` started after menu click starts a match (`handleEvent` mouse down + `testButton`).
- **Main loop:** `run()` — timer `gameLength` ms, `startTime` / `System.currentTimeMillis()`, ~`Thread.sleep(20)` per tick (`120` when `fPlayOn`).

## Coordinate system

- **Logical space:** positions use **0–1000** horizontal and vertical units (`ballX`, `p1X`, etc.).
- **Screen mapping:** `sx = x * nWidth / 1000`; ground line for entities at `7 * nHeight / 10` for slimes; ball at `4 * nHeight / 5 - y * nHeight / 1000`.

## Physics constants (`initStuff` / `init`)

| Mode | `JUMPVEL` | `SLIMEVEL` | `GRAVITY` |
|------|-----------|------------|-----------|
| Normal | 31 | 8 | 2 |
| Super Slime (`fSuperSlime`) | 65 | 16 | 8 |

Other constants: `SMILE_DIFF = 10`, `DAMPING = 7`, `MAX_TICKS_TOUCHING_GOAL = 60` (used as `60` in comparisons).

## Ball (`MoveBall`)

- Each tick: `ballY += --ballVY` then `ballX += ballVX` (pre-decrement `ballVY`).
- Slime collision: ellipse test `(ballX - pX)*2`, `(ballY - pY)`, distance squared in `(25², 125²)` with `n7 > 0` (below slime). Reflection + caps `ballVX` ±15, `ballVY` ±22. Sticky flags zero velocity. `fhold1`/`fhold2` force `(15,25)` / `(-15,25)`.
- Walls and backboard segments: literals `15`, `985`, `44`, `960`, `115`/`90`, `907`/`891`, `45`, `955`, `252`/`274`, ceiling `ballY < 34` damp `7/10`.

## Slimes (`MoveSlimers`)

- `p1X`/`p2X` clamp 50–950.
- Jump: `pY += (pYV -= GRAVITY)` when `pYV != 0`; landing `pY < 0` → `pY = 0`, `pYV = 0`.
- **AI:** `worldCup` → `controlP2v0` … `v3` by `worldCupRound`.

## Scoring (`checkScored`)

- Basket: `ballY < 263 && ballY <= 253 && ballOldY >= 253` and x in `[37,97]` or `[902,962]`.
- **Points:** 3 if `scoreTouch` and hoop side mismatch (`nScoreX < 500` vs `scoreTouch > 500` etc.), else 2.
- **Goal tending:** `p1TouchingGoal > 60` or `p2TouchingGoal > 60` (increment when `pX` in opponent’s “paint”).

## Rendering

- **Court:** blue `0..4/5` height, gray floor below; goals/backboards `DrawGoals`; slimes `DrawSlimers` (semicircle + polygon “glove”, eyes); ball yellow circle; status bar `DrawStatus`.
- **Menu:** `drawButtons` — five rects; `testButton` maps click to `gameLength`: `(1<<n)*60000` for n=0..3, n=4 → `worldCup=true`, `gameLength=120000`.

## Input (`handleEvent`)

- **Menu / colors:** `fCanChangeCol` — `S/s` P1 next color, `W/w` P1 prev; `K/k`/`Down` P2 next, `I/i`/`Up` P2 prev; `6` toggles super slime.
- **Play:** `A/D` P1 move; `W` jump if `p1Y==0`; `S` P1 sticky; `X` P1 hold shot; `J/L/I` P2 move/jump when `!worldCup`; arrows same; `Down` P2 sticky; `M` P2 hold; `B` double-buffer toggle.
- **AWT key codes:** `1004` Up, `1005` Down, `1006` Left, `1007` Right.

## World Cup / practice AI

- `worldCupRound` 0–3: prompt + `gameLength` 30000, 120000, 120000, 300000 ms; extra time +30s on tie; golden goal message; P2 color random by quarter.

## Assets

- **Title:** `getImage(getCodeBase(), "sdb.jpg")` — **404** on live site as of recovery; use placeholder UI.
