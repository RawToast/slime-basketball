import { SlimeGame } from "./game";

const canvas = document.getElementById("game") as HTMLCanvasElement;
const game = new SlimeGame(canvas);

function resizeCss() {
  const scale = Math.min(window.innerWidth / 600, window.innerHeight / 300);
  canvas.style.width = `${600 * scale}px`;
  canvas.style.height = `${300 * scale}px`;
}

function getLogicalPoint(ev: MouseEvent) {
  const r = canvas.getBoundingClientRect();
  return {
    x: ((ev.clientX - r.left) / r.width) * 600,
    y: ((ev.clientY - r.top) / r.height) * 300,
  };
}

canvas.addEventListener("mousedown", (ev) => {
  const { x, y } = getLogicalPoint(ev);
  game.handlePointerDown(x, y);
});

window.addEventListener("keydown", (e) => {
  game.handleKeyDown(e);
});

window.addEventListener("keyup", (e) => {
  game.handleKeyUp(e);
});

window.addEventListener("resize", resizeCss);
resizeCss();

function tick() {
  const ctx = canvas.getContext("2d");
  if (ctx && !game.inAsyncMatch) {
    game.render(ctx);
  }
  requestAnimationFrame(tick);
}
requestAnimationFrame(tick);
