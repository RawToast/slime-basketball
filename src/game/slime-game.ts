import { JAVA_ORANGE, PRIMARY, SECONDARY, SLIME_NAMES } from "./slime-data";

const sleep = (ms: number) => new Promise<void>((r) => setTimeout(r, ms));

function rgb(c: [number, number, number]) {
  return `rgb(${c[0]},${c[1]},${c[2]})`;
}

const BLUE = "rgb(0,0,255)";
const SKY = BLUE;

export class SlimeGame {
  nWidth = 600;
  nHeight = 300;

  p1Score = 0;
  p2Score = 0;
  p1X = 400;
  p2X = 600;
  p1Y = 0;
  p2Y = 0;
  p1Col = 0;
  p2Col = 1;

  p1OldX = 0;
  p2OldX = 0;
  p1OldY = 0;
  p2OldY = 0;
  p1XV = 0;
  p2XV = 0;
  p1YV = 0;
  p2YV = 0;

  ballX = 500;
  ballY = 400;
  ballVX = 0;
  ballVY = 0;
  ballOldX = 500;
  ballOldY = 400;

  promptMsg = "";
  replayData: number[][] = Array.from({ length: 200 }, () => new Array(8).fill(0));
  replayPos = 0;
  replayStart = 0;
  mousePressed = false;
  fCanChangeCol = false;
  fInPlay = false;
  fPictureMode = true;
  p1Blink = 0;
  p2Blink = 0;
  fP1Sticky = false;
  fP2Sticky = false;
  fP1Touched = false;
  fP2Touched = false;
  fhold1 = false;
  fhold2 = false;
  p1TouchingGoal = 0;
  p2TouchingGoal = 0;
  fEndGame = false;
  fPlayOn = false;
  nScoreX = 0;
  startTime = 0;
  gameTime = 0;
  scoringRun = 0;
  frenzyCol = 0;
  playOnTicks = 0;
  fExtraTime = false;
  fGoldenGoal = false;
  worldCup = false;
  worldCupRound = 0;
  lastTouch = 0;
  scoreTouch = 0;
  points = 2;
  gameLength = 60000;
  fSuperSlime = false;
  /** Matches applet **B** (direct framebuffer vs composited; off ≈ more smear / flicker). */
  doubleBuffered = true;

  JUMPVEL = 31;
  SLIMEVEL = 8;
  GRAVITY = 2;

  private pointsX = [0, 0, 0, 0];
  private pointsY = [0, 0, 0, 0];

  /** True while async runMatch owns the loop (skip idle RAF redraw duplication if desired). */
  inAsyncMatch = false;

  /** Skip ball integration during replay (original resets coords each frame; avoids drift). */
  private replayMode = false;

  private font = "bold 15px sans-serif";

  constructor(private canvas: HTMLCanvasElement) {
    this.fCanChangeCol = true;
    this.fPictureMode = true;
    this.initStuff();
  }

  initStuff() {
    this.fEndGame = true;
    this.p1X = 400;
    this.p1Y = 0;
    this.p2X = 600;
    this.p2Y = 0;
    this.p1XV = 0;
    this.p1YV = 0;
    this.p2XV = 0;
    this.p2YV = 0;
    this.p1Score = 0;
    this.p2Score = 0;
    this.ballX = 500;
    this.ballOldX = 500;
    this.ballY = 34;
    this.ballOldY = 34;
    this.ballVX = 0;
    this.ballVY = -this.ballVY + 13;
    this.replayPos = 0;
    this.replayStart = 0;
    this.fP2Touched = false;
    this.fP1Touched = false;
    this.playOnTicks = 10;
    this.fPlayOn = false;
    this.fExtraTime = false;
    this.fGoldenGoal = false;
    this.JUMPVEL = this.fSuperSlime ? 65 : 31;
    this.SLIMEVEL = this.fSuperSlime ? 16 : 8;
    this.GRAVITY = this.fSuperSlime ? 8 : 2;
  }

  makeTime(l: number) {
    let l2 = Math.floor(l / 10) % 100;
    let l3 = Math.floor(l / 1000) % 60;
    let l4 = Math.floor(l / 60000) % 60;
    let s = "";
    if (l4 < 10) s += "0";
    s += l4;
    s += ":";
    if (l3 < 10) s += "0";
    s += l3;
    s += ":";
    if (l2 < 10) s += "0";
    s += l2;
    return s;
  }

  getBallBounceX() {
    let n = this.ballVY + (Math.sqrt(this.ballVY * this.ballVY + 2 * this.ballY) | 0);
    let n2 = this.ballX + n * this.ballVX;
    if (n2 < 0) n2 = -n2;
    if (n2 > 1000) n2 = 1000 - n2;
    return n2 | 0;
  }

  getBallMaxY() {
    if (this.ballVY < 0) return this.ballY;
    return this.ballY + (((this.ballVY * this.ballVY) / 2) | 0);
  }

  checkScored() {
    if (
      this.ballY < 263 &&
      this.ballY <= 253 &&
      this.ballOldY >= 253 &&
      ((this.ballX <= 97 && this.ballX >= 37) || (this.ballX >= 902 && this.ballX <= 962))
    ) {
      this.scoreTouch = this.lastTouch;
      this.nScoreX = this.ballX;
      this.fPlayOn = true;
      this.playOnTicks = 10;
      return true;
    }
    return false;
  }

  saveReplayData() {
    const p = this.replayPos;
    this.replayData[p][0] = this.p1X;
    this.replayData[p][1] = this.p1Y;
    this.replayData[p][2] = this.p2X;
    this.replayData[p][3] = this.p2Y;
    this.replayData[p][4] = this.ballX;
    this.replayData[p][5] = this.ballY;
    this.replayData[p][6] = this.p1Col;
    this.replayData[p][7] = this.p2Col;
    this.replayPos++;
    if (this.replayPos >= 200) this.replayPos = 0;
    if (this.replayStart === this.replayPos) this.replayStart++;
    if (this.replayStart >= 200) this.replayStart = 0;
  }

  testButton(n: number, n2: number) {
    let n3 = 0;
    while (n3 < 5) {
      const left = ((2 * n3 + 1) * this.nWidth) / 10 - this.nWidth / 12;
      const right = ((2 * n3 + 1) * this.nWidth) / 10 + this.nWidth / 12;
      const top = (this.nHeight * 2) / 10;
      const bot = (this.nHeight * 3) / 10;
      if (n > left && n < right && n2 > top && n2 < bot) {
        if (n3 === 4) {
          this.gameLength = 120000;
          this.worldCup = true;
        } else {
          this.gameLength = (1 << n3) * 60000;
          this.worldCup = false;
        }
        return true;
      }
      n3++;
    }
    return false;
  }

  moveBall(g: CanvasRenderingContext2D) {
    const n = ((30 * this.nHeight) / 1000) | 0;
    let n2 = ((this.ballOldX * this.nWidth) / 1000) | 0;
    let n3 = ((4 * this.nHeight) / 5 - (this.ballOldY * this.nHeight) / 1000) | 0;
    g.fillStyle = SKY;
    g.beginPath();
    g.arc(n2, n3, n, 0, Math.PI * 2);
    g.fill();

    if (!this.replayMode) {
      this.ballY += --this.ballVY;
      this.ballX += this.ballVX;
    }

    if (!this.fEndGame && !this.replayMode) {
      let n4: number;
      let n5: number;
      let n6 = (this.ballX - this.p1X) * 2;
      let n7 = this.ballY - this.p1Y;
      let n8 = n6 * n6 + n7 * n7;
      let n9 = this.ballVX - this.p1XV;
      let n10 = this.ballVY - this.p1YV;
      if (n7 > 0 && n8 < 15625 && n8 > 25) {
        n5 = Math.sqrt(n8) | 0;
        n4 = ((n6 * n9 + n7 * n10) / n5) | 0;
        this.ballX = this.p1X + ((n6 * 63) / n5) | 0;
        this.ballY = this.p1Y + ((n7 * 125) / n5) | 0;
        if (n4 <= 0) {
          if (!this.fP1Sticky) {
            this.ballVY += this.p1YV - ((2 * n7 * n4) / n5);
            this.ballVX += (((this.p1XV - ((2 * n6 * n4) / n5)) * 7) / 10) | 0;
          } else {
            this.ballVX = 0;
            this.ballVY = 0;
          }
          if (this.ballVX < -15) this.ballVX = -15;
          if (this.ballVX > 15) this.ballVX = 15;
          if (this.ballVY < -22) this.ballVY = -22;
          if (this.ballVY > 22) this.ballVY = 22;
        }
        this.fP1Touched = true;
        if (this.fhold1) {
          this.ballVX = 15;
          this.ballVY = 25;
        }
        this.lastTouch = this.p1X;
      }
      n6 = (this.ballX - this.p2X) * 2;
      n7 = this.ballY - this.p2Y;
      n8 = n6 * n6 + n7 * n7;
      n9 = this.ballVX - this.p2XV;
      n10 = this.ballVY - this.p2YV;
      if (n7 > 0 && n8 < 15625 && n8 > 25) {
        n5 = Math.sqrt(n8) | 0;
        n4 = ((n6 * n9 + n7 * n10) / n5) | 0;
        this.ballX = this.p2X + ((n6 * 63) / n5) | 0;
        this.ballY = this.p2Y + ((n7 * 125) / n5) | 0;
        if (n4 <= 0) {
          if (!this.fP2Sticky) {
            this.ballVX += (((this.p2XV - ((2 * n6 * n4) / n5)) * 7) / 10) | 0;
            this.ballVY += this.p2YV - ((2 * n7 * n4) / n5);
          } else {
            this.ballVX = 0;
            this.ballVY = 0;
          }
          if (this.ballVX < -15) this.ballVX = -15;
          if (this.ballVX > 15) this.ballVX = 15;
          if (this.ballVY < -22) this.ballVY = -22;
          if (this.ballVY > 22) this.ballVY = 22;
        }
        this.fP2Touched = true;
        if (this.fhold2) {
          this.ballVX = -15;
          this.ballVY = 25;
        }
        this.lastTouch = this.p2X;
      }
      if (this.ballX < 15) {
        this.ballX = 15;
        this.ballVX = -this.ballVX;
      }
      if (this.ballX > 985) {
        this.ballX = 985;
        this.ballVX = -this.ballVX;
      }
      if (this.ballY >= 195 && this.ballY <= 405) {
        if (this.ballX <= 44) {
          this.ballX = 44;
          this.ballVX = -this.ballVX;
        }
        if (this.ballX >= 960) {
          this.ballX = 960;
          this.ballVX = -this.ballVX;
        }
      }
      if (this.ballY >= 252 && this.ballY <= 274) {
        if (this.ballX <= 115 && this.ballX >= 90) {
          if (this.ballOldX >= 115) {
            this.ballX = 115;
            this.ballVX = -this.ballVX;
          } else if (this.ballOldX <= 90) {
            this.ballX = 90;
            this.ballVX = -this.ballVX;
          }
          if (this.ballOldY >= 274) this.ballY = 274;
          if (this.ballOldY <= 252) this.ballY = 252;
          this.ballVY = -this.ballVY;
        }
        if (this.ballX <= 907 && this.ballX >= 891) {
          if (this.ballOldX >= 907) {
            this.ballX = 903;
            this.ballVX = -this.ballVX;
          } else if (this.ballOldX <= 891) {
            this.ballX = 891;
            this.ballVX = -this.ballVX;
          }
          if (this.ballOldY >= 274) this.ballY = 274;
          if (this.ballOldY <= 252) this.ballY = 252;
          this.ballVY = -this.ballVY;
        }
        if (this.ballX <= 45) {
          if (this.ballOldY >= 274) this.ballY = 274;
          if (this.ballOldY <= 252) this.ballY = 252;
          this.ballX = 45;
          this.ballVY = -this.ballVY;
          this.ballVX = -this.ballVX + 1;
        }
        if (this.ballX >= 955) {
          if (this.ballOldY >= 274) this.ballY = 274;
          if (this.ballOldY <= 252) this.ballY = 252;
          this.ballX = 955;
          this.ballVY = -this.ballVY;
          this.ballVX = -this.ballVX - 1;
        }
      }
      if (this.ballY < 34) {
        this.ballY = 34;
        this.ballVY = ((-this.ballVY * 7) / 10) | 0;
        this.ballVX = ((this.ballVX * 7) / 10) | 0;
      }
    }
    n2 = ((this.ballX * this.nWidth) / 1000) | 0;
    n3 = ((4 * this.nHeight) / 5 - (this.ballY * this.nHeight) / 1000) | 0;
    g.fillStyle = "rgb(255,255,0)";
    g.beginPath();
    g.arc(n2, n3, n, 0, Math.PI * 2);
    g.fill();
  }

  moveSlimers() {
    if (this.worldCup) {
      switch (this.worldCupRound) {
        case 0:
          this.controlP2v0();
          break;
        case 1:
          this.controlP2v1();
          break;
        case 2:
          this.controlP2v2();
          break;
        case 3:
          this.controlP2v3();
          break;
      }
    }
    this.p1X += this.p1XV;
    if (this.p1X < 50) this.p1X = 50;
    if (this.p1X > 950) this.p1X = 950;
    if (this.p1YV !== 0) {
      this.p1Y += (this.p1YV -= this.GRAVITY);
      if (this.p1Y < 0) {
        this.p1Y = 0;
        this.p1YV = 0;
      }
    }
    this.p2X += this.p2XV;
    if (this.p2X > 950) this.p2X = 950;
    if (this.p2X < 50) this.p2X = 50;
    if (this.p2YV !== 0) {
      this.p2Y += (this.p2YV -= this.GRAVITY);
      if (this.p2Y < 0) {
        this.p2Y = 0;
        this.p2YV = 0;
      }
    }
  }

  // --- AI controls (verbatim structure from SlimeDB.java) ---
  controlP2v0() {
    this.p2XV = 0;
    this.fhold2 = true;
    if (this.ballX > this.p2X + 5 && this.ballX < 960) this.fP2Sticky = true;
    if (this.ballX > this.p2X - 10) this.p2XV = this.SLIMEVEL;
    if (this.ballX + 30 > this.p2X && this.p2YV === 0) {
      this.fP2Sticky = false;
      this.p2YV = this.JUMPVEL;
    }
    if (this.ballX + 50 < this.p2X) {
      this.fP2Sticky = false;
      this.p2XV = -this.SLIMEVEL;
    }
    if (this.ballX > this.p2X + 50 && this.p2YV === 0 && this.ballY > 10 && this.ballY < 150) {
      this.p2YV = this.JUMPVEL;
    }
    if (this.p2TouchingGoal > 0 && 60 - this.p2TouchingGoal < 3 + (this.p2X - 850) / this.SLIMEVEL) {
      this.p2XV = -this.SLIMEVEL;
    }
  }

  controlP2v1() {
    let n: number;
    this.p2XV = 0;
    this.fhold2 = true;
    const n2 = this.getBallBounceX();
    const n3 = this.getBallMaxY();
    const n4 = (n = this.ballVY < 1 ? 1 : this.ballVY);
    if (n2 > 900) this.p2XV = this.SLIMEVEL;
    if (n2 + 20 < this.p2X) {
      this.fP2Sticky = false;
      this.p2XV = -this.SLIMEVEL;
    }
    if (this.ballX > this.p2X - 10) this.p2XV = this.SLIMEVEL;
    if (this.ballX + 30 > this.p2X && this.p2YV === 0) {
      this.fP2Sticky = false;
      this.p2YV = this.JUMPVEL;
    }
    if (n2 > this.p2X + 50 && this.p2YV === 0) this.p2XV = this.SLIMEVEL;
    if (this.ballX > this.p2X && this.ballX < 960) this.fP2Sticky = true;
    if (
      this.p2YV === 0 &&
      this.ballX > this.p1X - 120 &&
      this.ballX < this.p1X + 120 &&
      this.ballY > this.p1Y &&
      this.ballY < this.p1Y + 100 &&
      this.p1Y > 0
    ) {
      this.p2XV = this.SLIMEVEL;
    }
    const vyq1 = this.ballVY % 4 === 0;
    if (
      (this.p2Score >= this.p1Score && n2 < 200 && this.p2X > this.p1X) ||
      (n2 < this.p1X + 50 && n2 > this.p1X - 50 && vyq1 && this.p1X < 400 && this.p2X < 848)
    ) {
      if (this.p2X < 900) this.p2XV = this.SLIMEVEL;
      if (this.ballX > 800 && n2 > 950 && this.p2YV === 0 && n3 > 40) this.p2YV = this.JUMPVEL;
    }
    if (this.p2YV === this.JUMPVEL) {
      if (n3 < 110) this.p2YV = 0;
      if (this.ballX < this.p2X - 400) this.p2YV = 0;
      if (this.ballY < 80) this.p2YV = 0;
      if (this.ballX < 900 && this.p2X > 900) this.p2YV = 0;
      if (this.p2X < 150) this.p2YV = 0;
    }
    if (this.p2TouchingGoal > 0 && 60 - this.p2TouchingGoal < 3 + (this.p2X - 850) / this.SLIMEVEL) {
      this.p2XV = -this.SLIMEVEL;
    }
  }

  controlP2v2() {
    let n: number;
    this.fhold2 = true;
    const n2 = this.getBallBounceX();
    const n3 = this.getBallMaxY();
    const n4 = (n = this.ballVY < 1 ? 1 : this.ballVY);
    this.p2XV = this.p2X < 790 ? this.SLIMEVEL : this.p2X > 830 ? -this.SLIMEVEL : 0;
    if (n2 > 900) this.p2XV = this.SLIMEVEL;
    if (n2 + 20 < this.p2X) {
      this.fP2Sticky = false;
      this.p2XV = -this.SLIMEVEL;
    }
    if (this.ballX > this.p2X - 10) this.p2XV = this.SLIMEVEL;
    if (this.ballX + 30 > this.p2X && this.p2YV === 0) {
      this.fP2Sticky = false;
      this.p2YV = this.JUMPVEL;
    }
    if (n2 > this.p2X + 50 && this.p2YV === 0) this.p2XV = this.SLIMEVEL;
    if (this.ballX > this.p2X && this.ballX < 960) this.fP2Sticky = true;
    if (
      this.p2YV === 0 &&
      this.ballX > this.p1X - 120 &&
      this.ballX < this.p1X + 120 &&
      this.ballY > this.p1Y &&
      this.ballY < this.p1Y + 100 &&
      this.p1Y > 0
    ) {
      this.p2XV = this.SLIMEVEL;
    }
    const vyq2 = this.ballVY % 4 === 0;
    if (
      (this.p2Score >= this.p1Score && n2 < 200 && this.p2X > this.p1X) ||
      (n2 < this.p1X + 50 && n2 > this.p1X - 50 && vyq2 && this.p1X < 400 && this.p2X < 848)
    ) {
      if (this.p2X < 900) this.p2XV = this.SLIMEVEL;
      if (this.ballX > 800 && n2 > 950 && this.p2YV === 0 && n3 > 40) this.p2YV = this.JUMPVEL;
    }
    if (this.p2YV === this.JUMPVEL) {
      if (n3 < 110) this.p2YV = 0;
      if (this.ballX < this.p2X - 400) this.p2YV = 0;
      if (this.ballY < 80) this.p2YV = 0;
      if (this.ballX < 900 && this.p2X > 900) this.p2YV = 0;
    }
    if (this.p2YV === 0 && this.p2X < 400 && n2 > 500 && n3 > 50) this.p2YV = this.JUMPVEL;
    if (this.p2TouchingGoal > 0 && 60 - this.p2TouchingGoal < 3 + (this.p2X - 850) / this.SLIMEVEL) {
      this.p2XV = -this.SLIMEVEL;
    }
  }

  controlP2v3() {
    let n: number;
    this.fhold2 = true;
    const n2 = (this.SLIMEVEL * 4) / 3;
    const n3 = this.getBallBounceX();
    const n4 = this.getBallMaxY();
    const n5 = (n = this.ballVY < 1 ? 1 : this.ballVY);
    this.p2XV = this.p2X < 790 ? n2 : this.p2X > 830 ? -n2 : 0;
    if (n3 > 900) this.p2XV = n2;
    if (n3 + 20 < this.p2X) {
      this.fP2Sticky = false;
      this.p2XV = -n2;
    }
    if (this.ballX > this.p2X - 10) this.p2XV = n2;
    if (this.ballX + 30 > this.p2X && this.p2YV === 0) {
      this.fP2Sticky = false;
      this.p2YV = this.JUMPVEL;
    }
    if (n3 > this.p2X + 50 && this.p2YV === 0) this.p2XV = n2;
    if (this.ballX > this.p2X && this.ballX < 960) this.fP2Sticky = true;
    if (
      this.p2YV === 0 &&
      this.ballX > this.p1X - 120 &&
      this.ballX < this.p1X + 120 &&
      this.ballY > this.p1Y &&
      this.ballY < this.p1Y + 100 &&
      this.p1Y > 0
    ) {
      this.p2XV = n2;
    }
    const vyq3 = this.ballVY % 4 === 0;
    if (
      (this.p2Score >= this.p1Score && n3 < 200 && this.p2X > this.p1X) ||
      (n3 < this.p1X + 50 && n3 > this.p1X - 50 && vyq3 && this.p1X < 400 && this.p2X < 848)
    ) {
      if (this.p2X < 900) this.p2XV = n2;
      if (this.ballX > 800 && n3 > 950 && this.p2YV === 0 && n4 > 40) this.p2YV = this.JUMPVEL;
    }
    if (this.p2YV === this.JUMPVEL) {
      if (n4 < 110) this.p2YV = 0;
      if (this.ballX < this.p2X - 400) this.p2YV = 0;
      if (this.ballY < 80) this.p2YV = 0;
      if (this.ballX < 900 && this.p2X > 900) this.p2YV = 0;
      if (this.p2XV > 0 && n4 > 200 && n3 > this.p2X + 300) this.p2YV = 0;
    }
    if (this.p2YV === 0 && this.p2X < 400 && n3 > this.p2X + 400 && n4 > 50) this.p2YV = this.JUMPVEL;
    if (this.p2TouchingGoal > 0 && 60 - this.p2TouchingGoal < 3 + (this.p2X - 850) / n2) {
      this.p2XV = -n2;
    }
  }

  drawGoals(g: CanvasRenderingContext2D) {
    g.fillStyle = "#fff";
    g.fillRect(15, 120, 5, 60);
    g.fillRect(580, 120, 5, 60);
    g.fillRect(0, (4 * this.nHeight) / 5 + 2, this.nWidth / 10, 2);
    g.fillRect((this.nWidth * 9) / 10, (4 * this.nHeight) / 5 + 2, this.nWidth / 10, 2);
    let n2 = 0;
    while (n2 <= 26) {
      g.strokeStyle = "#fff";
      g.beginPath();
      g.moveTo(n2 + 25, 160);
      g.lineTo(n2 + 31, 180);
      g.stroke();
      g.beginPath();
      g.moveTo(61 - n2, 160);
      g.lineTo(56 - n2, 180);
      g.stroke();
      g.beginPath();
      g.moveTo(538 + n2, 160);
      g.lineTo(544 + n2, 180);
      g.stroke();
      g.beginPath();
      g.moveTo(574 - n2, 160);
      g.lineTo(569 - n2, 180);
      g.stroke();
      n2 += 5;
    }
    g.fillStyle = rgb(JAVA_ORANGE);
    g.fillRect(20, 160, 41, 3);
    g.fillRect(539, 160, 41, 3);
    const n3 = ((60 - this.p1TouchingGoal) * this.nWidth) / 120;
    g.fillStyle = rgb(SECONDARY[this.p1Col]!);
    g.fillRect(0, this.nHeight - 5, n3, 5);
    g.fillStyle = "#808080";
    g.fillRect(n3, this.nHeight - 5, this.nWidth / 2 - n3, 5);
    const n4 = this.nWidth - ((60 - this.p2TouchingGoal) * this.nWidth) / 120;
    g.fillStyle = rgb(SECONDARY[this.p2Col]!);
    g.fillRect(n4, this.nHeight - 5, this.nWidth, 5);
    g.fillStyle = "#808080";
    g.fillRect(this.nWidth / 2, this.nHeight - 5, n4 - this.nWidth / 2, 5);
    g.fillStyle = "#fff";
    g.fillRect(295, this.nHeight - 60, 5, 5);
  }

  drawSlimers(g: CanvasRenderingContext2D) {
    const n6 = this.nWidth / 10;
    const n7 = this.nHeight / 10;
    const n8 = this.nWidth / 50;
    const n9 = this.nHeight / 25;
    const n10 = (this.ballX * this.nWidth) / 1000;
    const n11 = (4 * this.nHeight) / 5 - (this.ballY * this.nHeight) / 1000;
    let n12 = ((this.p1OldX * this.nWidth) / 1000 - n6 / 2) | 0;
    let n13 = ((7 * this.nHeight) / 10 - (this.p1OldY * this.nHeight) / 1000) | 0;
    g.fillStyle = SKY;
    g.fillRect(n12, n13, n6, n7);
    n12 = ((this.p2OldX * this.nWidth) / 1000 - n6 / 2) | 0;
    n13 = ((7 * this.nHeight) / 10 - (this.p2OldY * this.nHeight) / 1000) | 0;
    g.fillRect(n12, n13, n6, n7);

    if (!this.fEndGame) {
      this.moveBall(g);
    }

    n12 = ((this.p1X * this.nWidth) / 1000 - n6 / 2) | 0;
    n13 = ((7 * this.nHeight) / 10 - (this.p1Y * this.nHeight) / 1000) | 0;
    let color2: [number, number, number];
    if (this.fSuperSlime) {
      this.frenzyCol = (this.frenzyCol + 1) % PRIMARY.length;
      color2 = PRIMARY[this.frenzyCol]!;
    } else {
      color2 = PRIMARY[this.p1Col]!;
    }
    g.fillStyle = rgb(color2);
    const cx1 = n12 + n6 / 2;
    const cy1 = n13 + n7;
    g.beginPath();
    g.ellipse(cx1, cy1, n6 / 2, n7, 0, 0, Math.PI, false);
    g.closePath();
    g.fill();
    g.fillStyle = rgb(SECONDARY[this.p1Col]!);
    this.pointsX[0] = this.pointsX[2] = n12 + n6 / 2;
    this.pointsX[1] = n12 + (n6 * 2) / 5;
    this.pointsX[3] = n12 + n6 / 8;
    this.pointsY[0] = n13;
    this.pointsY[1] = this.pointsY[3] = n13 + n7 / 2;
    this.pointsY[2] = n13 + n7;
    g.beginPath();
    g.moveTo(this.pointsX[0]!, this.pointsY[0]!);
    for (let i = 1; i < 4; i++) g.lineTo(this.pointsX[i]!, this.pointsY[i]!);
    g.closePath();
    g.fill();

    let n14 = this.p1X + 38;
    let n15 = this.p1Y - 60;
    n12 = ((n14 * this.nWidth) / 1000) | 0;
    n13 = ((7 * this.nHeight) / 10 - (n15 * this.nHeight) / 1000) | 0;
    let n16 = n12 - n10;
    let n17 = n13 - n11;
    let n18 = Math.sqrt(n16 * n16 + n17 * n17) | 0;
    let bl = Math.random() < 0.01;
    if (bl) this.p1Blink = 5;
    if (this.p1Blink === 0) {
      g.fillStyle = "#fff";
      g.beginPath();
      g.ellipse(n12 - n8 / 2, n13 - n9 / 2, n8 / 2, n9 / 2, 0, 0, Math.PI * 2);
      g.fill();
      if (n18 > 0 && !bl) {
        g.fillStyle = "#000";
        g.beginPath();
        g.ellipse(
          n12 - (4 * n16) / n18 - (3 * n8) / 4,
          n13 - (4 * n17) / n18 - (3 * n9) / 4,
          n8 / 4,
          n9 / 4,
          0,
          0,
          Math.PI * 2,
        );
        g.fill();
      }
    } else {
      this.p1Blink--;
    }
    if (this.p1Score > this.p2Score + 10) {
      const n5 = ((this.p1X * this.nWidth) / 1000) | 0;
      const n4 = ((7 * this.nHeight) / 10 - ((this.p1Y - 40) * this.nHeight) / 1000) | 0;
      const n3 = this.nWidth / 20;
      const n2 = this.nHeight / 20;
      g.strokeStyle = "#000";
      for (let na = 0; na < 3; na++) {
        g.beginPath();
        g.arc(n5 + n3 / 2, n4 + na + n2 / 2, n3 / 2, (-30 * Math.PI) / 180, (-180 * Math.PI) / 180, true);
        g.stroke();
      }
    }

    n12 = ((this.p2X * this.nWidth) / 1000 - n6 / 2) | 0;
    n13 = ((7 * this.nHeight) / 10 - (this.p2Y * this.nHeight) / 1000) | 0;
    let color: [number, number, number];
    if (this.fSuperSlime) {
      this.frenzyCol = (this.frenzyCol + 1) % PRIMARY.length;
      color = PRIMARY[this.frenzyCol]!;
    } else {
      color = PRIMARY[this.p2Col]!;
    }
    g.fillStyle = rgb(color);
    const cx2 = n12 + n6 / 2;
    const cy2 = n13 + n7;
    g.beginPath();
    g.ellipse(cx2, cy2, n6 / 2, n7, 0, 0, Math.PI, false);
    g.closePath();
    g.fill();
    g.fillStyle = rgb(SECONDARY[this.p2Col]!);
    this.pointsX[0] = this.pointsX[2] = n12 + n6 / 2;
    this.pointsX[1] = n12 + (n6 * 3) / 5;
    this.pointsX[3] = n12 + (n6 * 7) / 8;
    this.pointsY[0] = n13;
    this.pointsY[1] = this.pointsY[3] = n13 + n7 / 2;
    this.pointsY[2] = n13 + n7;
    g.beginPath();
    g.moveTo(this.pointsX[0]!, this.pointsY[0]!);
    for (let i = 1; i < 4; i++) g.lineTo(this.pointsX[i]!, this.pointsY[i]!);
    g.closePath();
    g.fill();

    n14 = this.p2X - 18;
    n15 = this.p2Y - 60;
    n12 = ((n14 * this.nWidth) / 1000) | 0;
    n13 = ((7 * this.nHeight) / 10 - (n15 * this.nHeight) / 1000) | 0;
    n16 = n12 - n10;
    n17 = n13 - n11;
    n18 = Math.sqrt(n16 * n16 + n17 * n17) | 0;
    bl = Math.random() < 0.01;
    if (bl) this.p2Blink = 5;
    if (this.p2Blink === 0) {
      g.fillStyle = bl ? "#808080" : "#fff";
      g.beginPath();
      g.ellipse(n12 - n8 / 2, n13 - n9 / 2, n8 / 2, n9 / 2, 0, 0, Math.PI * 2);
      g.fill();
      if (n18 > 0 && !bl) {
        g.fillStyle = "#000";
        g.beginPath();
        g.ellipse(
          n12 - (4 * n16) / n18 - (3 * n8) / 4,
          n13 - (4 * n17) / n18 - (3 * n9) / 4,
          n8 / 4,
          n9 / 4,
          0,
          0,
          Math.PI * 2,
        );
        g.fill();
      }
    } else {
      this.p2Blink--;
    }
    if (this.p2Score > this.p1Score + 10) {
      const n5 = this.nWidth / 20;
      const n4 = this.nHeight / 20;
      const n3 = ((this.p2X * this.nWidth) / 1000 - n5) | 0;
      const n2 = ((7 * this.nHeight) / 10 - ((this.p2Y - 40) * this.nHeight) / 1000) | 0;
      g.strokeStyle = "#000";
      for (let na = 0; na < 3; na++) {
        g.beginPath();
        g.arc(n3 + n5 / 2, n2 + na + n4 / 2, n5 / 2, (-10 * Math.PI) / 180, (-160 * Math.PI) / 180, true);
        g.stroke();
      }
    }
  }

  drawScores(g: CanvasRenderingContext2D) {
    const n = this.nHeight / 20;
    g.fillStyle = SKY;
    g.fillRect(0, 0, this.nWidth, n + 22);
    g.fillStyle = "#fff";
    g.font = this.font;
    const left = `${SLIME_NAMES[this.p1Col]} : ${this.p1Score}`;
    g.fillText(left, this.nWidth / 20, n);
    const right = `${this.p2Score} : ${SLIME_NAMES[this.p2Col]}`;
    g.fillText(right, this.nWidth - this.nWidth / 20 - g.measureText(right).width, n);
  }

  drawStatus(g: CanvasRenderingContext2D) {
    const string2 = this.makeTime(this.gameTime);
    const n = this.nHeight / 20;
    let string: string | null = null;
    g.font = this.font;
    let n2 = 0;
    let n3 = g.measureText(string2).width;
    if (this.worldCup) {
      switch (this.worldCupRound) {
        case 1:
          string = "Practice AI 2";
          break;
        case 2:
          string = "Practice AI 3";
          break;
        case 3:
          string = "Practice AI 4";
          break;
        default:
          string = "Practice AI 1";
      }
      if (this.fGoldenGoal) string = `${string} [Sudden Death]`;
      else if (this.fExtraTime) string = `${string} [Extra Time]`;
      n2 = g.measureText(string).width;
    }
    const n4 = Math.max(n2, n3);
    g.fillStyle = SKY;
    g.fillRect(this.nWidth / 2 - n4 / 2 - 5, 0, n4 + 10, n + 22);
    g.fillStyle = "#fff";
    g.fillText(string2, this.nWidth / 2 - n3 / 2, 20 + 15);
    if (string != null) {
      g.fillText(string, this.nWidth / 2 - n2 / 2, 20 + 15 - 18);
    }
  }

  drawButtons(g: CanvasRenderingContext2D) {
    const labels = ["1 minute", "2 minutes", "4 minutes", "8 minutes", "Practice AI"];
    g.font = this.font;
    const color = "rgb(0,0,128)";
    for (let n = 0; n < 5; n++) {
      const x = ((2 * n + 1) * this.nWidth) / 10;
      g.fillStyle = color;
      g.fillRect(x - this.nWidth / 12, (this.nHeight * 2) / 10, this.nWidth / 6, this.nHeight / 10);
      g.fillStyle = "#fff";
      const w = g.measureText(labels[n]!).width;
      g.fillText(labels[n]!, x - w / 2, (this.nHeight * 5) / 20 + 8);
    }
  }

  drawPromptArea(g: CanvasRenderingContext2D) {
    g.fillStyle = "#808080";
    g.fillRect(0, (4 * this.nHeight) / 5 + 6, this.nWidth, this.nHeight / 5 - 10);
    this.drawPromptLine(g, this.promptMsg, 0);
  }

  drawPromptLine(g: CanvasRenderingContext2D, str: string, line: number) {
    if (!str) return;
    g.font = this.font;
    g.fillStyle = "#d3d3d3";
    const w = g.measureText(str).width;
    g.fillText(str, (this.nWidth - w) / 2, (this.nHeight * 4) / 5 + 15 * (line + 1) + 10);
  }

  drawPicture(g: CanvasRenderingContext2D) {
    const grd = g.createLinearGradient(0, 0, 0, this.nHeight);
    grd.addColorStop(0, "#1a3a6e");
    grd.addColorStop(1, "#4a7aba");
    g.fillStyle = grd;
    g.fillRect(0, 0, this.nWidth, this.nHeight);
    g.fillStyle = "#fff";
    g.font = "bold 22px sans-serif";
    const t = "Slime Dunk Basketball";
    g.fillText(t, (this.nWidth - g.measureText(t).width) / 2, this.nHeight / 2 - 20);
    g.font = this.font;
    const sub = "Click to continue";
    g.fillText(sub, (this.nWidth - g.measureText(sub).width) / 2, this.nHeight / 2 + 20);
    g.font = "11px sans-serif";
    g.fillStyle = "rgba(255,255,255,0.85)";
    const cred = "Original applet: Q. Pendragon & Slime Sports Team · slimegames.co.uk/basketball";
    g.fillText(cred, (this.nWidth - g.measureText(cred).width) / 2, this.nHeight - 16);
  }

  async promptBox(title: string, subtitle: string) {
    this.modalTitle = title;
    this.modalSubtitle = subtitle;
    const g = this.canvas.getContext("2d");
    if (g) this.renderPlayFrame(g);
    await sleep(4000);
    this.modalTitle = null;
    this.modalSubtitle = null;
  }

  private modalTitle: string | null = null;
  private modalSubtitle: string | null = null;

  drawModal(g: CanvasRenderingContext2D) {
    if (!this.modalTitle) return;
    g.font = this.font;
    const w1 = g.measureText(this.modalTitle).width;
    const w2 = g.measureText(this.modalSubtitle!).width;
    const n3 = Math.max(w1, w2);
    g.fillStyle = "#404040";
    g.fillRect(this.nWidth / 2 - n3 / 2 - 20, (this.nHeight * 2) / 5, n3 + 40, this.nHeight / 5);
    g.fillStyle = "#fff";
    g.fillText(this.modalTitle, this.nWidth / 2 - w1 / 2, (this.nHeight * 9) / 20);
    g.fillText(this.modalSubtitle!, this.nWidth / 2 - w2 / 2, (this.nHeight * 11) / 20);
  }

  async replayFrame(
    n: number,
    n2: number,
    n3: number,
    n4: number,
    n5: number,
    bl: boolean,
    g: CanvasRenderingContext2D,
  ) {
    if (bl) {
      this.ballX = -1000;
      this.ballOldX = 500;
      this.ballY = -1000;
      this.ballOldY = 500;
      this.p2OldY = -10000;
      this.p2OldX = -10000;
      this.p1OldY = -10000;
      this.p1OldX = -10000;
    } else {
      const n6 = n !== 0 ? n - 1 : 199;
      this.p1OldX = this.replayData[n6]![0]!;
      this.p1OldY = this.replayData[n6]![1]!;
      this.p2OldX = this.replayData[n6]![2]!;
      this.p2OldY = this.replayData[n6]![3]!;
      if (n === 0) {
        this.ballOldX = 500;
        this.ballOldY = 200;
      } else {
        this.ballOldX = this.replayData[n6]![4]!;
        this.ballOldY = this.replayData[n6]![5]!;
      }
    }
    this.p1X = this.replayData[n]![0]!;
    this.p1Y = this.replayData[n]![1]!;
    this.p2X = this.replayData[n]![2]!;
    this.p2Y = this.replayData[n]![3]!;
    this.ballX = this.replayData[n]![4]!;
    this.ballY = this.replayData[n]![5]!;
    this.p1Col = this.replayData[n]![6]!;
    this.p2Col = this.replayData[n]![7]!;
    this.ballVX = 0;
    this.ballVY = 1;
    this.replayMode = true;
    if ((n / 10) % 2 > 0) {
      g.fillStyle = "#f00";
      g.fillText("Replay...", n2, n3);
    } else {
      g.fillStyle = SKY;
      g.fillRect(n2, n3 - n5, n4, n5 * 2);
    }
    this.drawSlimers(g);
    this.drawGoals(g);
    this.replayMode = false;
    await sleep(20);
  }

  async doReplay(g: CanvasRenderingContext2D) {
    g.font = this.font;
    const msg = "Replay...";
    const w = g.measureText(msg).width;
    const h = 15;
    const n3 = this.nWidth / 2 - w / 2;
    const n4 = this.nHeight / 2 - h;
    this.promptMsg = "Click the mouse to continue...";
    this.mousePressed = false;
    let n5 = this.replayPos - 1;
    while (!this.mousePressed) {
      if (++n5 >= 200) n5 = 0;
      if (n5 === this.replayPos) {
        await sleep(1000);
        n5 = this.replayStart;
        this.render(g);
      }
      await this.replayFrame(n5, n3, n4, w, h, false, g);
    }
    this.promptMsg = "";
    this.render(g);
  }

  render(g: CanvasRenderingContext2D) {
    g.setTransform(1, 0, 0, 1, 0, 0);
    g.imageSmoothingEnabled = false;
    if (this.fPictureMode) {
      this.drawPicture(g);
    } else {
      if (this.doubleBuffered) {
        g.fillStyle = SKY;
        g.fillRect(0, 0, this.nWidth, (4 * this.nHeight) / 5);
        g.fillStyle = "#808080";
        g.fillRect(0, (4 * this.nHeight) / 5, this.nWidth, this.nHeight / 5);
      }
      g.fillStyle = "#fff";
      this.drawGoals(g);
      this.drawScores(g);
    }
    if (!this.fInPlay && !this.fPictureMode) {
      this.drawSlimers(g);
      this.drawButtons(g);
    }
    this.drawPromptArea(g);
    if (!this.fInPlay && !this.fPictureMode) {
      g.font = this.font;
      g.fillStyle = "#fff";
      const title = this.fSuperSlime ? "Super Slime Dunk!" : "Slime Dunk Basketball!";
      g.fillText(title, this.nWidth / 2 - g.measureText(title).width / 2, this.nHeight / 2 - 15);
      const url = "http://slimedb.tripod.com";
      g.fillText(url, this.nWidth / 2 - g.measureText(url).width / 2, this.nHeight / 2 + 30);
    }
    this.drawModal(g);
  }

  renderPlayFrame(g: CanvasRenderingContext2D) {
    g.setTransform(1, 0, 0, 1, 0, 0);
    if (this.doubleBuffered) {
      g.fillStyle = SKY;
      g.fillRect(0, 0, this.nWidth, (4 * this.nHeight) / 5);
      g.fillStyle = "#808080";
      g.fillRect(0, (4 * this.nHeight) / 5, this.nWidth, this.nHeight / 5);
    }
    this.drawGoals(g);
    this.drawScores(g);
    this.drawSlimers(g);
    this.drawStatus(g);
    this.drawPromptArea(g);
    this.drawModal(g);
  }

  /** After a basket, click within ~2.5s triggers replay (matches applet mouse gate). */
  scorePauseActive = false;

  async runMatch(g: CanvasRenderingContext2D) {
    this.inAsyncMatch = true;
    this.worldCupRound = 0;
    try {
      do {
        this.initStuff();
        this.replayStart = 0;
        this.replayPos = 0;
        this.scoringRun = 0;
        this.fP2Touched = false;
        this.fP1Touched = false;
        this.gameTime = 0;
        this.startTime = Date.now();
        this.fEndGame = false;
        this.fCanChangeCol = false;
        this.mousePressed = false;
        this.gameTime = this.gameLength;
        this.fInPlay = true;
        this.fEndGame = false;

        if (this.worldCup) {
          this.renderPlayFrame(g);
          do {
            this.p2Col =
              ((Math.random() * (PRIMARY.length / 4)) | 0) +
              ((this.worldCupRound * PRIMARY.length) / 4 | 0);
          } while (this.p1Col === this.p2Col);
          const vs = `${SLIME_NAMES[this.p1Col]} vs. ${SLIME_NAMES[this.p2Col]}`;
          switch (this.worldCupRound) {
            case 0:
              await this.promptBox("Practice AI 1", vs);
              this.gameLength = 30000;
              break;
            case 1:
              await this.promptBox("Practice AI 2", vs);
              this.gameLength = 120000;
              break;
            case 2:
              await this.promptBox("Practice AI 3", vs);
              this.gameLength = 120000;
              break;
            case 3:
              await this.promptBox("Practice AI 4", vs);
              this.gameLength = 300000;
              break;
          }
        }

        if (!this.worldCup) {
          this.renderPlayFrame(g);
          await sleep(100);
        }

        while (this.gameTime > 0 || (this.worldCup && this.worldCupRound > 0 && this.p1Score === this.p2Score)) {
          this.gameTime = this.startTime + this.gameLength - Date.now();
          if (this.gameTime < 0) this.gameTime = 0;

          if (
            this.worldCup &&
            !this.fExtraTime &&
            this.gameTime <= 0 &&
            this.worldCupRound > 0 &&
            this.p1Score === this.p2Score
          ) {
            const s1 = this.p1Score === 0 ? " nil" : ` ${this.p1Score}`;
            await this.promptBox(
              `The score is ${SLIME_NAMES[this.p1Col]}${s1}, ${SLIME_NAMES[this.p2Col]}${s1}.`,
              "And the game goes into extra time...",
            );
            this.startTime += 30000;
            this.gameTime += 30000;
            this.fExtraTime = true;
          } else if (this.gameTime <= 0 && this.fExtraTime && !this.fGoldenGoal && this.p1Score === this.p2Score) {
            this.fGoldenGoal = true;
            const s1 = this.p1Score === 0 ? " nil" : ` ${this.p1Score}`;
            await this.promptBox(
              `The score is ${SLIME_NAMES[this.p1Col]}${s1}, ${SLIME_NAMES[this.p2Col]}${s1}, and the game goes into Sudden Death.`,
              "The next player to score will win the game!",
            );
          }

          this.saveReplayData();
          this.p1OldX = this.p1X;
          this.p1OldY = this.p1Y;
          this.p2OldX = this.p2X;
          this.p2OldY = this.p2Y;
          this.ballOldX = this.ballX;
          this.ballOldY = this.ballY;
          this.moveSlimers();
          this.renderPlayFrame(g);

          this.p1TouchingGoal = this.p1X < 150 || this.p1X > 850 ? this.p1TouchingGoal + 1 : 0;
          this.p2TouchingGoal = this.p2X > 850 || this.p2X < 150 ? this.p2TouchingGoal + 1 : 0;

          if (this.fPlayOn) {
            this.playOnTicks--;
          } else {
            this.fPlayOn = this.checkScored();
          }

          if (this.playOnTicks === 0 || this.p1TouchingGoal > 60 || this.p2TouchingGoal > 60) {
            const l = Date.now();
            if (this.p1TouchingGoal > 60) {
              this.p2Score++;
              this.promptMsg = `${SLIME_NAMES[this.p1Col]} pinged for goal tending!`;
              this.p2X = 850;
              this.p1X = 500;
              this.ballX = 850;
              this.ballY = 200;
            } else if (this.p2TouchingGoal > 60) {
              this.p1Score++;
              this.promptMsg = `${SLIME_NAMES[this.p2Col]} pinged for goal tending!`;
              this.p2X = 500;
              this.p1X = 150;
              this.ballX = 150;
              this.ballY = 200;
            } else if (this.nScoreX < 500) {
              if (this.scoreTouch > 500) {
                this.points = 3;
                this.p2Score += this.points;
                this.promptMsg = `${SLIME_NAMES[this.p2Col]} sinks the three!`;
              } else {
                this.points = 2;
                this.p2Score += this.points;
                this.promptMsg = `${SLIME_NAMES[this.p2Col]} Scores!`;
              }
              this.p2X = 500;
              this.p1X = 150;
              this.ballX = 150;
              this.ballY = 200;
            } else {
              if (this.scoreTouch < 500) {
                this.points = 3;
                this.p1Score += this.points;
                this.promptMsg = `${SLIME_NAMES[this.p1Col]} sinks the three!`;
              } else {
                this.points = 2;
                this.p1Score += this.points;
                this.promptMsg = `${SLIME_NAMES[this.p1Col]} Scores!`;
              }
              this.p2X = 850;
              this.p1X = 500;
              this.ballX = 850;
              this.ballY = 200;
            }
            this.drawPromptArea(g);
            this.drawPromptLine(g, "Click mouse for replay...", 1);
            this.mousePressed = false;
            this.scorePauseActive = true;
            await sleep(2500);
            this.scorePauseActive = false;
            if (this.mousePressed) {
              await this.doReplay(g);
            }
            this.promptMsg = "";
            this.playOnTicks = 10;
            this.fPlayOn = false;
            this.startTime += Date.now() - l;
            this.ballVX = 0;
            this.ballVY = 0;
            if (this.nScoreX > 500) {
              this.p2X = 850;
              this.p1X = 500;
              this.p2Y = 0;
              this.p1Y = 0;
              this.ballX = 850;
              this.ballY = 200;
            }
            if (this.nScoreX < 500) {
              this.p2X = 500;
              this.p1X = 150;
              this.p2Y = 0;
              this.p1Y = 0;
              this.ballX = 150;
              this.ballY = 200;
            }
            this.replayPos = 0;
            this.replayStart = 0;
          }

          await sleep(this.fPlayOn ? 120 : 20);
        }

        this.fEndGame = true;
        if (this.fPlayOn) {
          if (this.nScoreX < 500) {
            this.points = this.lastTouch > 500 ? 3 : 2;
            this.p2Score += this.points;
            this.promptMsg = `${SLIME_NAMES[this.p2Col]} scores at the buzzer!`;
          } else {
            this.points = this.lastTouch < 500 ? 3 : 2;
            this.p1Score += this.points;
            this.promptMsg = `${SLIME_NAMES[this.p1Col]} scores at the buzzer!`;
          }
          this.drawPromptArea(g);
        } else {
          this.drawPromptLine(g, "And that's the final buzzer!", 0);
        }
        this.renderPlayFrame(g);

        if (this.worldCup) {
          if (this.p1Score === this.p2Score) {
            this.drawPromptLine(g, "It's a tie at full time, here at Slime Coliseum!", 1);
            await this.promptBox("You played well, but a draw is not enough.", "You have been eliminated.");
            this.worldCup = false;
          } else if (this.p1Score >= this.p2Score) {
            const msgs = [
              `${SLIME_NAMES[this.p1Col]} qualifies for the next AI!`,
              `${SLIME_NAMES[this.p1Col]} proceeds to the next AI!`,
              `${SLIME_NAMES[this.p1Col]} is through to the next AI!`,
              `${SLIME_NAMES[this.p1Col]} has defeated every AI!`,
            ];
            this.drawPromptLine(g, msgs[this.worldCupRound]!, 1);
            if (this.worldCupRound === 3) {
              this.worldCup = false;
              await this.promptBox("You have beaten all the AIs!", "Now it's time for you to play a human!");
            } else {
              this.worldCupRound++;
            }
          } else {
            switch (this.worldCupRound) {
              case 0:
              case 1:
                await this.promptBox("You have been eliminated.", "Goodbye.");
                break;
              case 2:
                await this.promptBox("You have been knocked out of this practice session.", "You played well.");
                break;
              case 3:
                await this.promptBox("You almost won.", "Are you satisfied with that?");
                break;
            }
            this.worldCup = false;
          }
        } else if (this.p1Score === this.p2Score) {
          this.drawPromptLine(g, "It's a draw at full time, here at Slime Coliseum!", 1);
        } else if (this.p1Score < this.p2Score) {
          this.drawPromptLine(
            g,
            `${SLIME_NAMES[this.p2Col]} (${this.p2Score})    def. ${SLIME_NAMES[this.p1Col]} (${this.p1Score})`,
            1,
          );
        } else {
          this.drawPromptLine(
            g,
            `${SLIME_NAMES[this.p1Col]} (${this.p1Score})    def. ${SLIME_NAMES[this.p2Col]} (${this.p2Score})`,
            1,
          );
        }
        this.renderPlayFrame(g);
        await sleep(5000);
        this.initStuff();
      } while (this.worldCup);
    } finally {
      this.fCanChangeCol = true;
      this.fInPlay = false;
      this.inAsyncMatch = false;
      this.render(g);
    }
  }

  handlePointerDown(lx: number, ly: number) {
    if (this.scorePauseActive) {
      this.mousePressed = true;
      return;
    }
    this.mousePressed = true;
    if (this.fPictureMode) {
      this.fPictureMode = false;
      this.promptMsg = "Choose an option to play...";
      return;
    }
    if (!this.fInPlay && this.testButton(lx, ly)) {
      this.fInPlay = true;
      this.promptMsg = "";
      const g = this.canvas.getContext("2d");
      if (g) void this.runMatch(g);
    }
  }

  cycleP1Next() {
    do {
      this.p1Col = this.p1Col !== PRIMARY.length - 1 ? this.p1Col + 1 : 0;
    } while (this.p1Col === this.p2Col);
  }
  cycleP1Prev() {
    do {
      this.p1Col = this.p1Col === 0 ? PRIMARY.length - 1 : this.p1Col - 1;
    } while (this.p1Col === this.p2Col);
  }
  cycleP2Next() {
    do {
      this.p2Col = this.p2Col !== PRIMARY.length - 1 ? this.p2Col + 1 : 0;
    } while (this.p2Col === this.p1Col);
  }
  cycleP2Prev() {
    do {
      this.p2Col = this.p2Col === 0 ? PRIMARY.length - 1 : this.p2Col - 1;
    } while (this.p1Col === this.p2Col);
  }

  handleKeyDown(e: KeyboardEvent) {
    const k = e.key;
    if (!this.fInPlay) {
      if (this.fCanChangeCol) {
        if (k === "s" || k === "S") {
          this.cycleP1Next();
          e.preventDefault();
        } else if (k === "w" || k === "W") {
          this.cycleP1Prev();
          e.preventDefault();
        } else if (k === "k" || k === "K" || k === "ArrowDown") {
          this.cycleP2Next();
          e.preventDefault();
        } else if (k === "i" || k === "I" || k === "ArrowUp") {
          this.cycleP2Prev();
          e.preventDefault();
        } else if (k === "6") {
          this.fSuperSlime = !this.fSuperSlime;
          this.JUMPVEL = this.fSuperSlime ? 65 : 31;
          this.SLIMEVEL = this.fSuperSlime ? 16 : 8;
          this.GRAVITY = this.fSuperSlime ? 8 : 2;
          e.preventDefault();
        }
      }
      return;
    }

    if (this.fEndGame) return;

    if (k === "b" || k === "B") {
      this.doubleBuffered = !this.doubleBuffered;
      e.preventDefault();
      return;
    }

    if (k === "s" || k === "S") {
      this.fP1Sticky = true;
      e.preventDefault();
    } else if (k === "k" || k === "K" || k === "ArrowDown") {
      if (!this.worldCup) this.fP2Sticky = true;
      e.preventDefault();
    } else if (k === "x" || k === "X") {
      this.fhold1 = true;
      e.preventDefault();
    } else if (k === "m" || k === "M") {
      this.fhold2 = true;
      e.preventDefault();
    } else if (k === "a" || k === "A") {
      this.p1XV = -this.SLIMEVEL;
      e.preventDefault();
    } else if (k === "d" || k === "D") {
      this.p1XV = this.SLIMEVEL;
      e.preventDefault();
    } else if (k === "w" || k === "W") {
      if (this.p1Y === 0) this.p1YV = this.JUMPVEL;
      e.preventDefault();
    } else if (k === "j" || k === "J" || k === "ArrowLeft") {
      if (!this.worldCup) this.p2XV = -this.SLIMEVEL;
      e.preventDefault();
    } else if (k === "l" || k === "L" || k === "ArrowRight") {
      if (!this.worldCup) this.p2XV = this.SLIMEVEL;
      e.preventDefault();
    } else if (k === "i" || k === "I" || k === "ArrowUp") {
      if (this.p2Y === 0 && !this.worldCup) this.p2YV = this.JUMPVEL;
      e.preventDefault();
    } else if (k === " " || k === "Spacebar") {
      this.mousePressed = true;
      e.preventDefault();
    }
  }

  handleKeyUp(e: KeyboardEvent) {
    const k = e.key;
    if (k === "s" || k === "S") {
      this.fP1Sticky = false;
      e.preventDefault();
    } else if (k === "k" || k === "K" || k === "ArrowDown") {
      this.fP2Sticky = false;
      e.preventDefault();
    } else if (k === "x" || k === "X") {
      this.fhold1 = false;
      e.preventDefault();
    } else if (k === "m" || k === "M") {
      this.fhold2 = false;
      e.preventDefault();
    } else if (k === "a" || k === "A") {
      if (this.p1XV < 0) this.p1XV = 0;
      e.preventDefault();
    } else if (k === "d" || k === "D") {
      if (this.p1XV > 0) this.p1XV = 0;
      e.preventDefault();
    } else if (k === "j" || k === "J" || k === "ArrowLeft") {
      if (this.p2XV < 0 && !this.worldCup) this.p2XV = 0;
      e.preventDefault();
    } else if (k === "l" || k === "L" || k === "ArrowRight") {
      if (this.p2XV > 0 && !this.worldCup) this.p2XV = 0;
      e.preventDefault();
    }
  }
}
