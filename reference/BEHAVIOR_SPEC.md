# Verification checklist (Slime Dunk Canvas port)

Use this to confirm faithful behavior against `SlimeDB.java`.

**Automated sanity:** from repo root, `bunx tsc --noEmit` should pass. Run the game with `bun run dev` and open http://localhost:3000 .

## Boot / menu

- [ ] First view is title/picture mode; click advances to options screen (no match start).
- [ ] Options show five duration buttons: 1 / 2 / 4 / 8 minutes and “Practice AI”.
- [ ] Clicking 1/2/4/8 sets non–world-cup match with correct millisecond length (`(1<<n)*60000`).
- [ ] Clicking “Practice AI” sets `worldCup` and `gameLength = 120000`.
- [ ] On menu, `S`/`W` cycle P1 team color; `K`/`Down` and `I`/`Up` cycle P2 color; no duplicate colors.
- [ ] Key `6` toggles super slime; title text switches “Super Slime Dunk!” vs “Slime Dunk Basketball!”.
- [ ] Key `B` during play toggles double-buffered full redraw (off ≈ smearing / flicker, like the applet’s direct draw mode).

## Match loop

- [ ] ~50 Hz simulation (`sleep(20)` equivalent); `fPlayOn` uses slower `sleep(120)`.
- [ ] Timer counts down from `gameLength`; display `MM:SS:CS` via `MakeTime` logic (`gameTime` in ms, `/10` for centiseconds).
- [ ] Slimes move with `SLIMEVEL`; jump only from ground (`y==0`); gravity `GRAVITY` matches normal/super.

## Ball and collisions

- [ ] Ball integrates `ballY += --ballVY` then `ballX += ballVX`.
- [ ] Slime hits use squared-distance test and reflection rules; velocity caps ±15 / ±22.
- [ ] Sticky (`S`/`Down`) holds ball with zero velocity until release.
- [ ] Shoot hold (`X`/`M`) applies directed impulse `(±15,25)`.

## Scoring and resets

- [ ] Score only when ball crosses hoop plane per `checkScored` (y band and x ranges).
- [ ] 2 vs 3 points from `lastTouch` / hoop side (`scoreTouch`).
- [ ] Goal tending: defending slime in goal area increments counter; at 60 ticks opponent scores + message + reset positions.
- [ ] After score: prompt, optional replay on click within window, positions reset per `nScoreX` branch.

## AI (practice)

- [ ] `worldCupRound` 0–3 selects `controlP2v0` … `v3`.
- [ ] Human P2 controls disabled when `worldCup` (per key handler).

## End of game

- [ ] Buzzer: tie message or winner with scores; practice tournament messages and `worldCup` reset when eliminated or champion.
- [ ] Returns to menu with `fCanChangeCol` true after `run()` completes.

## Display

- [ ] Logical resolution **600×300** scaled with letterboxing; drawing order matches `paint` / loop (`DrawSlimers` → goals → status / scores).
