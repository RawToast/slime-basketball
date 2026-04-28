/*
 * Decompiled with CFR 0.152.
 */
import java.applet.Applet;
import java.awt.Color;
import java.awt.Event;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Image;

public class SlimeDB
extends Applet
implements Runnable {
    private Image image;
    private int nWidth;
    private int nHeight;
    private int p1Score;
    private int p2Score;
    private int p1X;
    private int p2X;
    private int p1Y;
    private int p2Y;
    private int p1Col;
    private int p2Col = 1;
    private String[] slimeColText = new String[]{"Argentina", "Belgium", "Australia", "Iceland", "Cameroon", "China", "Costa Rica", "Croatia", "Denmark", "Ecuador", "Mexico", "France", "USA", "Italy", "Japan", "Russia", "Paraguay", "Poland", "Portugal", "Ireland", "Saudi Arabia", "Senegal", "Slovenia", "Spain", "South Africa", "South Korea", "Sweden", "Tunisia", "Turkey", "Uruguay", "Brazil", "England", "Germany"};
    private Color darkRed = new Color(128, 0, 0);
    private Color darkGreen = new Color(0, 128, 0);
    private Color darkBlue = new Color(0, 0, 128);
    private Color[] slimaryCols = new Color[]{Color.cyan, Color.red, Color.green, Color.white, this.darkGreen, Color.white, this.darkRed, this.darkRed, new Color(119, 41, 28), Color.yellow, Color.green, Color.white, Color.white, new Color(128, 128, 255), this.darkBlue, Color.white, Color.red, Color.white, new Color(119, 41, 28), Color.green, Color.white, Color.white, Color.white, new Color(185, 30, 2), Color.white, Color.red, new Color(252, 239, 82), Color.white, Color.red, new Color(16, 180, 180), new Color(241, 245, 71), new Color(230, 230, 230), Color.white};
    private Color[] secondaryCols = new Color[]{Color.white, Color.black, Color.yellow, new Color(128, 128, 255), Color.red, Color.red, this.darkBlue, Color.white, Color.white, this.darkBlue, Color.green, Color.blue, this.darkBlue, Color.white, Color.white, Color.blue, Color.white, Color.red, this.darkGreen, Color.white, new Color(128, 255, 128), new Color(255, 128, 0), this.darkGreen, this.darkBlue, new Color(13, 131, 10), Color.white, Color.blue, Color.red, Color.white, Color.black, new Color(7, 177, 33), Color.red, Color.black};
    private int p1OldX;
    private int p2OldX;
    private int p1OldY;
    private int p2OldY;
    private int p1XV;
    private int p2XV;
    private int p1YV;
    private int p2YV;
    private int ballX;
    private int ballY;
    private int ballVX;
    private int ballVY;
    private int ballOldX;
    private int ballOldY;
    private Graphics screen;
    private String promptMsg;
    private int[][] replayData;
    private int replayPos;
    private int replayStart;
    private boolean mousePressed;
    private boolean fCanChangeCol;
    private boolean fInPlay;
    private boolean fPictureMode;
    private int p1Blink;
    private int p2Blink;
    private boolean fP1Sticky;
    private boolean fP2Sticky;
    private boolean fP1Touched;
    private boolean fP2Touched;
    private boolean fhold1;
    private boolean fhold2;
    private int p1TouchingGoal;
    private int p2TouchingGoal;
    private Thread gameThread;
    private boolean fEndGame;
    private boolean fPlayOn;
    private int nScoreX;
    private long startTime;
    private long gameTime;
    private int scoringRun;
    private int frenzyCol = 0;
    private int playOnTicks;
    private Image backBuffer;
    private final int SMILE_DIFF = 10;
    private final int DAMPING = 7;
    private final int MAX_TICKS_TOUCHING_GOAL = 60;
    private int JUMPVEL;
    private int SLIMEVEL;
    private int GRAVITY;
    private int gameLength;
    private int points = 2;
    private int lastTouch;
    private int scoreTouch;
    private boolean worldCup = false;
    private int worldCupRound = 0;
    private boolean fExtraTime;
    private boolean fGoldenGoal;
    private boolean fSuperSlime;
    private boolean doubleBuffered;
    private int[] pointsX = new int[4];
    private int[] pointsY = new int[4];

    public SlimeDB() {
        this.replayData = new int[200][8];
    }

    private void DoReplay() {
        FontMetrics fontMetrics = this.screen.getFontMetrics();
        int n = fontMetrics.stringWidth("Replay...");
        int n2 = fontMetrics.getHeight();
        int n3 = this.nWidth / 2 - n / 2;
        int n4 = this.nHeight / 2 - n2;
        this.promptMsg = "Click the mouse to continue...";
        this.mousePressed = false;
        int n5 = this.replayPos - 1;
        while (!this.mousePressed) {
            if (++n5 >= 200) {
                n5 = 0;
            }
            if (n5 == this.replayPos) {
                try {
                    Thread.sleep(1000L);
                }
                catch (InterruptedException interruptedException) {}
                n5 = this.replayStart;
                this.paint(this.getGraphics());
            }
            this.ReplayFrame(n5, n3, n4, n, n2, false);
            this.flip();
        }
        this.promptMsg = "";
        this.paint(this.getGraphics());
    }

    private void DrawGoals() {
        int n = 9;
        this.screen.setColor(Color.white);
        this.screen.fillRect(15, 120, 5, 60);
        this.screen.fillRect(580, 120, 5, 60);
        this.screen.fillRect(0, 4 * this.nHeight / 5 + 2, this.nWidth / 10, 2);
        this.screen.fillRect(this.nWidth * 9 / 10, 4 * this.nHeight / 5 + 2, this.nWidth / 10, 2);
        int n2 = 0;
        while (n2 <= 26) {
            this.screen.drawLine(n2 + 25, 160, n2 + 31, 180);
            this.screen.drawLine(61 - n2, 160, 56 - n2, 180);
            this.screen.drawLine(538 + n2, 160, 544 + n2, 180);
            this.screen.drawLine(574 - n2, 160, 569 - n2, 180);
            n2 += 5;
        }
        this.screen.setColor(Color.orange);
        this.screen.fillRect(20, 160, 41, 3);
        this.screen.fillRect(539, 160, 41, 3);
        int n3 = (60 - this.p1TouchingGoal) * this.nWidth / 120;
        this.screen.setColor(this.secondaryCols[this.p1Col]);
        this.screen.fillRect(0, this.nHeight - 5, n3, 5);
        this.screen.setColor(Color.gray);
        this.screen.fillRect(n3, this.nHeight - 5, this.nWidth / 2 - n3, 5);
        int n4 = this.nWidth - (60 - this.p2TouchingGoal) * this.nWidth / 120;
        this.screen.setColor(this.secondaryCols[this.p2Col]);
        this.screen.fillRect(n4, this.nHeight - 5, this.nWidth, 5);
        this.screen.setColor(Color.gray);
        this.screen.fillRect(this.nWidth / 2, this.nHeight - 5, n4 - this.nWidth / 2, 5);
        this.screen.setColor(Color.white);
        this.screen.fillRect(295, this.nHeight - 60, 5, 5);
    }

    private void DrawSlimers() {
        Color color;
        int n;
        int n2;
        int n3;
        int n4;
        int n5;
        boolean bl;
        Color color2;
        int n6 = this.nWidth / 10;
        int n7 = this.nHeight / 10;
        int n8 = this.nWidth / 50;
        int n9 = this.nHeight / 25;
        int n10 = this.ballX * this.nWidth / 1000;
        int n11 = 4 * this.nHeight / 5 - this.ballY * this.nHeight / 1000;
        int n12 = this.p1OldX * this.nWidth / 1000 - n6 / 2;
        int n13 = 7 * this.nHeight / 10 - this.p1OldY * this.nHeight / 1000;
        this.screen.setColor(Color.blue);
        this.screen.fillRect(n12, n13, n6, n7);
        n12 = this.p2OldX * this.nWidth / 1000 - n6 / 2;
        n13 = 7 * this.nHeight / 10 - this.p2OldY * this.nHeight / 1000;
        this.screen.setColor(Color.blue);
        this.screen.fillRect(n12, n13, n6, n7);
        if (!this.fEndGame) {
            this.MoveBall();
        }
        n12 = this.p1X * this.nWidth / 1000 - n6 / 2;
        n13 = 7 * this.nHeight / 10 - this.p1Y * this.nHeight / 1000;
        if (this.fSuperSlime) {
            this.frenzyCol = (this.frenzyCol + 1) % this.slimaryCols.length;
            color2 = this.slimaryCols[this.frenzyCol];
        } else {
            color2 = this.slimaryCols[this.p1Col];
        }
        this.screen.setColor(color2);
        this.screen.fillArc(n12, n13, n6, 2 * n7, 0, 180);
        this.screen.setColor(this.secondaryCols[this.p1Col]);
        this.pointsX[0] = this.pointsX[2] = n12 + n6 / 2;
        this.pointsX[1] = n12 + n6 * 2 / 5;
        this.pointsX[3] = n12 + n6 / 8;
        this.pointsY[0] = n13;
        this.pointsY[1] = this.pointsY[3] = n13 + n7 / 2;
        this.pointsY[2] = n13 + n7;
        this.screen.fillPolygon(this.pointsX, this.pointsY, 4);
        int n14 = this.p1X + 38;
        int n15 = this.p1Y - 60;
        n12 = n14 * this.nWidth / 1000;
        n13 = 7 * this.nHeight / 10 - n15 * this.nHeight / 1000;
        int n16 = n12 - n10;
        int n17 = n13 - n11;
        int n18 = (int)Math.sqrt(n16 * n16 + n17 * n17);
        boolean bl2 = bl = Math.random() < 0.01;
        if (bl) {
            this.p1Blink = 5;
        }
        if (this.p1Blink == 0) {
            this.screen.setColor(Color.white);
            this.screen.fillOval(n12 - n8, n13 - n9, n8, n9);
            if (n18 > 0 && !bl) {
                this.screen.setColor(Color.black);
                this.screen.fillOval(n12 - 4 * n16 / n18 - 3 * n8 / 4, n13 - 4 * n17 / n18 - 3 * n9 / 4, n8 / 2, n9 / 2);
            }
        } else {
            --this.p1Blink;
        }
        if (this.p1Score > this.p2Score + 10) {
            n5 = this.p1X * this.nWidth / 1000;
            n4 = 7 * this.nHeight / 10 - (this.p1Y - 40) * this.nHeight / 1000;
            n3 = this.nWidth / 20;
            n2 = this.nHeight / 20;
            n = 0;
            do {
                this.screen.setColor(Color.black);
                this.screen.drawArc(n5, n4 + n, n3, n2, -30, -150);
            } while (++n < 3);
        }
        n12 = this.p2X * this.nWidth / 1000 - n6 / 2;
        n13 = 7 * this.nHeight / 10 - this.p2Y * this.nHeight / 1000;
        if (this.fSuperSlime) {
            this.frenzyCol = (this.frenzyCol + 1) % this.slimaryCols.length;
            color = this.slimaryCols[this.frenzyCol];
        } else {
            color = this.slimaryCols[this.p2Col];
        }
        this.screen.setColor(color);
        this.screen.fillArc(n12, n13, n6, 2 * n7, 0, 180);
        this.screen.setColor(this.secondaryCols[this.p2Col]);
        this.pointsX[0] = this.pointsX[2] = n12 + n6 / 2;
        this.pointsX[1] = n12 + n6 * 3 / 5;
        this.pointsX[3] = n12 + n6 * 7 / 8;
        this.pointsY[0] = n13;
        this.pointsY[1] = this.pointsY[3] = n13 + n7 / 2;
        this.pointsY[2] = n13 + n7;
        this.screen.fillPolygon(this.pointsX, this.pointsY, 4);
        n14 = this.p2X - 18;
        n15 = this.p2Y - 60;
        n12 = n14 * this.nWidth / 1000;
        n13 = 7 * this.nHeight / 10 - n15 * this.nHeight / 1000;
        n16 = n12 - n10;
        n17 = n13 - n11;
        n18 = (int)Math.sqrt(n16 * n16 + n17 * n17);
        boolean bl3 = bl = Math.random() < 0.01;
        if (bl) {
            this.p2Blink = 5;
        }
        if (this.p2Blink == 0) {
            this.screen.setColor(bl ? Color.gray : Color.white);
            this.screen.fillOval(n12 - n8, n13 - n9, n8, n9);
            if (n18 > 0 && !bl) {
                this.screen.setColor(Color.black);
                this.screen.fillOval(n12 - 4 * n16 / n18 - 3 * n8 / 4, n13 - 4 * n17 / n18 - 3 * n9 / 4, n8 / 2, n9 / 2);
            }
        } else {
            --this.p2Blink;
        }
        if (this.p2Score > this.p1Score + 10) {
            n5 = this.nWidth / 20;
            n4 = this.nHeight / 20;
            n3 = this.p2X * this.nWidth / 1000 - n5;
            n2 = 7 * this.nHeight / 10 - (this.p2Y - 40) * this.nHeight / 1000;
            n = 0;
            do {
                this.screen.setColor(Color.black);
                this.screen.drawArc(n3, n2 + n, n5, n4, -10, -150);
            } while (++n < 3);
        }
    }

    private void DrawStatus() {
        Graphics graphics = this.screen;
        FontMetrics fontMetrics = this.screen.getFontMetrics();
        String string = null;
        String string2 = this.MakeTime(this.gameTime);
        int n = this.nHeight / 20;
        int n2 = 0;
        int n3 = fontMetrics.stringWidth(string2);
        if (this.worldCup) {
            switch (this.worldCupRound) {
                case 1: {
                    string = "Practice AI 2";
                    break;
                }
                case 2: {
                    string = "Practice AI 3";
                    break;
                }
                case 3: {
                    string = "Practice AI 4";
                    break;
                }
                default: {
                    string = "Practice AI 1";
                }
            }
            if (this.fGoldenGoal) {
                string = String.valueOf(string) + " [Sudden Death]";
            } else if (this.fExtraTime) {
                string = String.valueOf(string) + " [Extra Time]";
            }
            n2 = fontMetrics.stringWidth(string);
        }
        int n4 = n2 > n3 ? n2 : n3;
        graphics.setColor(Color.blue);
        graphics.fillRect(this.nWidth / 2 - n4 / 2 - 5, 0, n4 + 10, n + 22);
        graphics.setColor(Color.white);
        this.screen.drawString(string2, this.nWidth / 2 - n3 / 2, fontMetrics.getAscent() + 20);
        if (string != null) {
            this.screen.drawString(string, this.nWidth / 2 - n2 / 2, fontMetrics.getAscent() + 20 - fontMetrics.getHeight());
        }
    }

    private String MakeTime(long l) {
        long l2 = l / 10L % 100L;
        long l3 = l / 1000L % 60L;
        long l4 = l / 60000L % 60L;
        String string = "";
        if (l4 < 10L) {
            string = String.valueOf(string) + "0";
        }
        string = String.valueOf(string) + l4;
        string = String.valueOf(string) + ":";
        if (l3 < 10L) {
            string = String.valueOf(string) + "0";
        }
        string = String.valueOf(string) + l3;
        string = String.valueOf(string) + ":";
        if (l2 < 10L) {
            string = String.valueOf(string) + "0";
        }
        string = String.valueOf(string) + l2;
        return string;
    }

    private void MoveBall() {
        int n = 30 * this.nHeight / 1000;
        int n2 = this.ballOldX * this.nWidth / 1000;
        int n3 = 4 * this.nHeight / 5 - this.ballOldY * this.nHeight / 1000;
        this.screen.setColor(Color.blue);
        this.screen.fillOval(n2 - n, n3 - n, n * 2, n * 2);
        this.ballY += --this.ballVY;
        this.ballX += this.ballVX;
        if (!this.fEndGame) {
            int n4;
            int n5;
            int n6 = (this.ballX - this.p1X) * 2;
            int n7 = this.ballY - this.p1Y;
            int n8 = n6 * n6 + n7 * n7;
            int n9 = this.ballVX - this.p1XV;
            int n10 = this.ballVY - this.p1YV;
            if (n7 > 0 && n8 < 15625 && n8 > 25) {
                n5 = (int)Math.sqrt(n8);
                n4 = (n6 * n9 + n7 * n10) / n5;
                this.ballX = this.p1X + n6 * 63 / n5;
                this.ballY = this.p1Y + n7 * 125 / n5;
                if (n4 <= 0) {
                    if (!this.fP1Sticky) {
                        this.ballVY += this.p1YV - 2 * n7 * n4 / n5;
                        this.ballVX += (this.p1XV - 2 * n6 * n4 / n5) * 7 / 10;
                    } else {
                        this.ballVX = 0;
                        this.ballVY = 0;
                    }
                    if (this.ballVX < -15) {
                        this.ballVX = -15;
                    }
                    if (this.ballVX > 15) {
                        this.ballVX = 15;
                    }
                    if (this.ballVY < -22) {
                        this.ballVY = -22;
                    }
                    if (this.ballVY > 22) {
                        this.ballVY = 22;
                    }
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
                n5 = (int)Math.sqrt(n8);
                n4 = (n6 * n9 + n7 * n10) / n5;
                this.ballX = this.p2X + n6 * 63 / n5;
                this.ballY = this.p2Y + n7 * 125 / n5;
                if (n4 <= 0) {
                    if (!this.fP2Sticky) {
                        this.ballVX += (this.p2XV - 2 * n6 * n4 / n5) * 7 / 10;
                        this.ballVY += this.p2YV - 2 * n7 * n4 / n5;
                    } else {
                        this.ballVX = 0;
                        this.ballVY = 0;
                    }
                    if (this.ballVX < -15) {
                        this.ballVX = -15;
                    }
                    if (this.ballVX > 15) {
                        this.ballVX = 15;
                    }
                    if (this.ballVY < -22) {
                        this.ballVY = -22;
                    }
                    if (this.ballVY > 22) {
                        this.ballVY = 22;
                    }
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
                    if (this.ballOldY >= 274) {
                        this.ballY = 274;
                    }
                    if (this.ballOldY <= 252) {
                        this.ballY = 252;
                    }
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
                    if (this.ballOldY >= 274) {
                        this.ballY = 274;
                    }
                    if (this.ballOldY <= 252) {
                        this.ballY = 252;
                    }
                    this.ballVY = -this.ballVY;
                }
                if (this.ballX <= 45) {
                    if (this.ballOldY >= 274) {
                        this.ballY = 274;
                    }
                    if (this.ballOldY <= 252) {
                        this.ballY = 252;
                    }
                    this.ballX = 45;
                    this.ballVY = -this.ballVY;
                    this.ballVX = -this.ballVX + 1;
                }
                if (this.ballX >= 955) {
                    if (this.ballOldY >= 274) {
                        this.ballY = 274;
                    }
                    if (this.ballOldY <= 252) {
                        this.ballY = 252;
                    }
                    this.ballX = 955;
                    this.ballVY = -this.ballVY;
                    this.ballVX = -this.ballVX - 1;
                }
            }
            if (this.ballY < 34) {
                this.ballY = 34;
                this.ballVY = -this.ballVY * 7 / 10;
                this.ballVX = this.ballVX * 7 / 10;
            }
        }
        n2 = this.ballX * this.nWidth / 1000;
        n3 = 4 * this.nHeight / 5 - this.ballY * this.nHeight / 1000;
        this.screen.setColor(Color.yellow);
        this.screen.fillOval(n2 - n, n3 - n, n * 2, n * 2);
    }

    private void MoveSlimers() {
        if (this.worldCup) {
            switch (this.worldCupRound) {
                case 0: {
                    this.controlP2v0();
                    break;
                }
                case 1: {
                    this.controlP2v1();
                    break;
                }
                case 2: {
                    this.controlP2v2();
                    break;
                }
                case 3: {
                    this.controlP2v3();
                    break;
                }
            }
        }
        this.p1X += this.p1XV;
        if (this.p1X < 50) {
            this.p1X = 50;
        }
        if (this.p1X > 950) {
            this.p1X = 950;
        }
        if (this.p1YV != 0) {
            this.p1Y += (this.p1YV -= this.GRAVITY);
            if (this.p1Y < 0) {
                this.p1Y = 0;
                this.p1YV = 0;
            }
        }
        this.p2X += this.p2XV;
        if (this.p2X > 950) {
            this.p2X = 950;
        }
        if (this.p2X < 50) {
            this.p2X = 50;
        }
        if (this.p2YV != 0) {
            this.p2Y += (this.p2YV -= this.GRAVITY);
            if (this.p2Y < 0) {
                this.p2Y = 0;
                this.p2YV = 0;
            }
        }
    }

    private void ReplayFrame(int n, int n2, int n3, int n4, int n5, boolean bl) {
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
            int n6 = n != 0 ? n - 1 : 199;
            this.p1OldX = this.replayData[n6][0];
            this.p1OldY = this.replayData[n6][1];
            this.p2OldX = this.replayData[n6][2];
            this.p2OldY = this.replayData[n6][3];
            if (n == 0) {
                this.ballOldX = 500;
                this.ballOldY = 200;
            } else {
                this.ballOldX = this.replayData[n6][4];
                this.ballOldY = this.replayData[n6][5];
            }
        }
        this.p1X = this.replayData[n][0];
        this.p1Y = this.replayData[n][1];
        this.p2X = this.replayData[n][2];
        this.p2Y = this.replayData[n][3];
        this.ballX = this.replayData[n][4];
        this.ballY = this.replayData[n][5];
        this.p1Col = this.replayData[n][6];
        this.p2Col = this.replayData[n][7];
        this.ballVX = 0;
        this.ballVY = 1;
        if (n / 10 % 2 > 0) {
            this.screen.setColor(Color.red);
            this.screen.drawString("Replay...", n2, n3);
        } else {
            this.screen.setColor(Color.blue);
            this.screen.fillRect(n2, n3 - n5, n4, n5 * 2);
        }
        this.DrawSlimers();
        this.DrawGoals();
        try {
            Thread.sleep(20L);
            return;
        }
        catch (InterruptedException interruptedException) {
            return;
        }
    }

    private void SaveReplayData() {
        this.replayData[this.replayPos][0] = this.p1X;
        this.replayData[this.replayPos][1] = this.p1Y;
        this.replayData[this.replayPos][2] = this.p2X;
        this.replayData[this.replayPos][3] = this.p2Y;
        this.replayData[this.replayPos][4] = this.ballX;
        this.replayData[this.replayPos][5] = this.ballY;
        this.replayData[this.replayPos][6] = this.p1Col;
        this.replayData[this.replayPos][7] = this.p2Col;
        ++this.replayPos;
        if (this.replayPos >= 200) {
            this.replayPos = 0;
        }
        if (this.replayStart == this.replayPos) {
            ++this.replayStart;
        }
        if (this.replayStart >= 200) {
            this.replayStart = 0;
        }
    }

    public boolean checkScored() {
        if (this.ballY < 263 && this.ballY <= 253 && this.ballOldY >= 253 && (this.ballX <= 97 && this.ballX >= 37 || this.ballX >= 902 && this.ballX <= 962)) {
            this.scoreTouch = this.lastTouch;
            this.nScoreX = this.ballX;
            this.fPlayOn = true;
            this.playOnTicks = 10;
            return true;
        }
        return false;
    }

    private void controlP2v0() {
        this.p2XV = 0;
        this.fhold2 = true;
        if (this.ballX > this.p2X + 5 && this.ballX < 960) {
            this.fP2Sticky = true;
        }
        if (this.ballX > this.p2X - 10) {
            this.p2XV = this.SLIMEVEL;
        }
        if (this.ballX + 30 > this.p2X && this.p2YV == 0) {
            this.fP2Sticky = false;
            this.p2YV = this.JUMPVEL;
        }
        if (this.ballX + 50 < this.p2X) {
            this.fP2Sticky = false;
            this.p2XV = -this.SLIMEVEL;
        }
        if (this.ballX > this.p2X + 50 && this.p2YV == 0 && this.ballY > 10 && this.ballY < 150) {
            this.p2YV = this.JUMPVEL;
        }
        if (this.p2TouchingGoal > 0 && 60 - this.p2TouchingGoal < 3 + (this.p2X - 850) / this.SLIMEVEL) {
            this.p2XV = -this.SLIMEVEL;
        }
    }

    private void controlP2v1() {
        int n;
        this.p2XV = 0;
        this.fhold2 = true;
        int n2 = this.getBallBounceX();
        int n3 = this.getBallMaxY();
        int n4 = n = this.ballVY < 1 ? 1 : this.ballVY;
        if (n2 > 900) {
            this.p2XV = this.SLIMEVEL;
        }
        if (n2 + 20 < this.p2X) {
            this.fP2Sticky = false;
            this.p2XV = -this.SLIMEVEL;
        }
        if (this.ballX > this.p2X - 10) {
            this.p2XV = this.SLIMEVEL;
        }
        if (this.ballX + 30 > this.p2X && this.p2YV == 0) {
            this.fP2Sticky = false;
            this.p2YV = this.JUMPVEL;
        }
        if (n2 > this.p2X + 50 && this.p2YV == 0) {
            this.p2XV = this.SLIMEVEL;
        }
        if (this.ballX > this.p2X && this.ballX < 960) {
            this.fP2Sticky = true;
        }
        if (this.p2YV == 0 && this.ballX > this.p1X - 120 && this.ballX < this.p1X + 120 && this.ballY > this.p1Y && this.ballY < this.p1Y + 100 && this.p1Y > 0) {
            this.p2XV = this.SLIMEVEL;
        }
        if (this.p2Score >= this.p1Score && n2 < 200 && this.p2X > this.p1X || n2 < this.p1X + 50 && n2 > this.p1X - 50 && this.ballVY / 4 == 0 && this.p1X < 400 && this.p2X < 848) {
            if (this.p2X < 900) {
                this.p2XV = this.SLIMEVEL;
            }
            if (this.ballX > 800 && n2 > 950 && this.p2YV == 0 && n3 > 40) {
                this.p2YV = this.JUMPVEL;
            }
        }
        if (this.p2YV == this.JUMPVEL) {
            if (n3 < 110) {
                this.p2YV = 0;
            }
            if (this.ballX < this.p2X - 400) {
                this.p2YV = 0;
            }
            if (this.ballY < 80) {
                this.p2YV = 0;
            }
            if (this.ballX < 900 && this.p2X > 900) {
                this.p2YV = 0;
            }
            if (this.p2X < 150) {
                this.p2YV = 0;
            }
        }
        if (this.p2TouchingGoal > 0 && 60 - this.p2TouchingGoal < 3 + (this.p2X - 850) / this.SLIMEVEL) {
            this.p2XV = -this.SLIMEVEL;
        }
    }

    private void controlP2v2() {
        int n;
        this.fhold2 = true;
        int n2 = this.getBallBounceX();
        int n3 = this.getBallMaxY();
        int n4 = n = this.ballVY < 1 ? 1 : this.ballVY;
        this.p2XV = this.p2X < 790 ? this.SLIMEVEL : (this.p2X > 830 ? -this.SLIMEVEL : 0);
        if (n2 > 900) {
            this.p2XV = this.SLIMEVEL;
        }
        if (n2 + 20 < this.p2X) {
            this.fP2Sticky = false;
            this.p2XV = -this.SLIMEVEL;
        }
        if (this.ballX > this.p2X - 10) {
            this.p2XV = this.SLIMEVEL;
        }
        if (this.ballX + 30 > this.p2X && this.p2YV == 0) {
            this.fP2Sticky = false;
            this.p2YV = this.JUMPVEL;
        }
        if (n2 > this.p2X + 50 && this.p2YV == 0) {
            this.p2XV = this.SLIMEVEL;
        }
        if (this.ballX > this.p2X && this.ballX < 960) {
            this.fP2Sticky = true;
        }
        if (this.p2YV == 0 && this.ballX > this.p1X - 120 && this.ballX < this.p1X + 120 && this.ballY > this.p1Y && this.ballY < this.p1Y + 100 && this.p1Y > 0) {
            this.p2XV = this.SLIMEVEL;
        }
        if (this.p2Score >= this.p1Score && n2 < 200 && this.p2X > this.p1X || n2 < this.p1X + 50 && n2 > this.p1X - 50 && this.ballVY / 4 == 0 && this.p1X < 400 && this.p2X < 848) {
            if (this.p2X < 900) {
                this.p2XV = this.SLIMEVEL;
            }
            if (this.ballX > 800 && n2 > 950 && this.p2YV == 0 && n3 > 40) {
                this.p2YV = this.JUMPVEL;
            }
        }
        if (this.p2YV == this.JUMPVEL) {
            if (n3 < 110) {
                this.p2YV = 0;
            }
            if (this.ballX < this.p2X - 400) {
                this.p2YV = 0;
            }
            if (this.ballY < 80) {
                this.p2YV = 0;
            }
            if (this.ballX < 900 && this.p2X > 900) {
                this.p2YV = 0;
            }
        }
        if (this.p2YV == 0 && this.p2X < 400 && n2 > 500 && n3 > 50) {
            this.p2YV = this.JUMPVEL;
        }
        if (this.p2TouchingGoal > 0 && 60 - this.p2TouchingGoal < 3 + (this.p2X - 850) / this.SLIMEVEL) {
            this.p2XV = -this.SLIMEVEL;
        }
    }

    private void controlP2v3() {
        int n;
        this.fhold2 = true;
        int n2 = this.SLIMEVEL * 4 / 3;
        int n3 = this.getBallBounceX();
        int n4 = this.getBallMaxY();
        int n5 = n = this.ballVY < 1 ? 1 : this.ballVY;
        this.p2XV = this.p2X < 790 ? n2 : (this.p2X > 830 ? -n2 : 0);
        if (n3 > 900) {
            this.p2XV = n2;
        }
        if (n3 + 20 < this.p2X) {
            this.fP2Sticky = false;
            this.p2XV = -n2;
        }
        if (this.ballX > this.p2X - 10) {
            this.p2XV = n2;
        }
        if (this.ballX + 30 > this.p2X && this.p2YV == 0) {
            this.fP2Sticky = false;
            this.p2YV = this.JUMPVEL;
        }
        if (n3 > this.p2X + 50 && this.p2YV == 0) {
            this.p2XV = n2;
        }
        if (this.ballX > this.p2X && this.ballX < 960) {
            this.fP2Sticky = true;
        }
        if (this.p2YV == 0 && this.ballX > this.p1X - 120 && this.ballX < this.p1X + 120 && this.ballY > this.p1Y && this.ballY < this.p1Y + 100 && this.p1Y > 0) {
            this.p2XV = n2;
        }
        if (this.p2Score >= this.p1Score && n3 < 200 && this.p2X > this.p1X || n3 < this.p1X + 50 && n3 > this.p1X - 50 && this.ballVY / 4 == 0 && this.p1X < 400 && this.p2X < 848) {
            if (this.p2X < 900) {
                this.p2XV = n2;
            }
            if (this.ballX > 800 && n3 > 950 && this.p2YV == 0 && n4 > 40) {
                this.p2YV = this.JUMPVEL;
            }
        }
        if (this.p2YV == this.JUMPVEL) {
            if (n4 < 110) {
                this.p2YV = 0;
            }
            if (this.ballX < this.p2X - 400) {
                this.p2YV = 0;
            }
            if (this.ballY < 80) {
                this.p2YV = 0;
            }
            if (this.ballX < 900 && this.p2X > 900) {
                this.p2YV = 0;
            }
            if (this.p2XV > 0 && n4 > 200 && n3 > this.p2X + 300) {
                this.p2YV = 0;
            }
        }
        if (this.p2YV == 0 && this.p2X < 400 && n3 > this.p2X + 400 && n4 > 50) {
            this.p2YV = this.JUMPVEL;
        }
        if (this.p2TouchingGoal > 0 && 60 - this.p2TouchingGoal < 3 + (this.p2X - 850) / n2) {
            this.p2XV = -n2;
        }
    }

    public void destroy() {
        this.gameThread.stop();
        this.gameThread = null;
    }

    private void drawButtons() {
        String[] stringArray = new String[]{"1 minute", "2 minutes", "4 minutes", "8 minutes", "Practice AI"};
        FontMetrics fontMetrics = this.screen.getFontMetrics();
        Color color = new Color(0, 0, 128);
        int n = 0;
        while (n < 5) {
            this.screen.setColor(color);
            this.screen.fillRect((2 * n + 1) * this.nWidth / 10 - this.nWidth / 12, this.nHeight * 2 / 10, this.nWidth / 6, this.nHeight / 10);
            this.screen.setColor(Color.white);
            this.screen.drawString(stringArray[n], (2 * n + 1) * this.nWidth / 10 - fontMetrics.stringWidth(stringArray[n]) / 2, this.nHeight * 5 / 20 + fontMetrics.getHeight() / 2);
            ++n;
        }
        this.flip();
    }

    public void drawPrompt() {
        this.screen.setColor(Color.gray);
        this.screen.fillRect(0, 4 * this.nHeight / 5 + 6, this.nWidth, this.nHeight / 5 - 10);
        this.drawPrompt(this.promptMsg, 0);
    }

    public void drawPrompt(String string, int n) {
        FontMetrics fontMetrics = this.screen.getFontMetrics();
        this.screen.setColor(Color.lightGray);
        this.screen.drawString(string, (this.nWidth - fontMetrics.stringWidth(string)) / 2, this.nHeight * 4 / 5 + fontMetrics.getHeight() * (n + 1) + 10);
    }

    private void drawScores() {
        Graphics graphics = this.screen;
        int n = this.nHeight / 20;
        FontMetrics fontMetrics = this.screen.getFontMetrics();
        int n2 = fontMetrics.stringWidth("Replay...");
        graphics.setColor(Color.blue);
        graphics.fillRect(0, 0, this.nWidth, n + 22);
        graphics.setColor(Color.white);
        graphics.drawString(String.valueOf(this.slimeColText[this.p1Col]) + " : " + this.p1Score, this.nWidth / 20, n);
        String string = String.valueOf(this.p2Score) + " : " + this.slimeColText[this.p2Col];
        graphics.drawString(string, this.nWidth - this.nWidth / 20 - fontMetrics.stringWidth(string), n);
    }

    private void flip() {
        if (this.doubleBuffered) {
            this.getGraphics().drawImage(this.backBuffer, 0, 0, null);
        }
    }

    private int getBallBounceX() {
        int n = this.ballVY + (int)Math.sqrt(this.ballVY * this.ballVY + 2 * this.ballY);
        int n2 = this.ballX + n * this.ballVX;
        if (n2 < 0) {
            n2 = -n2;
        }
        if (n2 > 1000) {
            n2 = 1000 - n2;
        }
        return n2;
    }

    private int getBallMaxY() {
        if (this.ballVY < 0) {
            return this.ballY;
        }
        return this.ballY + this.ballVY * this.ballVY / 2;
    }

    /*
     * Unable to fully structure code
     */
    public boolean handleEvent(Event var1_1) {
        switch (var1_1.id) {
            case 503: {
                this.showStatus("Slime Dunk Basketball: http://slimedb.tripod.com");
                this.requestFocus();
                ** break;
            }
            case 501: {
                this.mousePressed = true;
                if (this.fPictureMode) {
                    this.fPictureMode = false;
                    this.promptMsg = "Choose an option to play...";
                    this.repaint();
                    ** break;
                }
                if (!this.fInPlay && this.testButton(var1_1.x, var1_1.y)) {
                    this.fEndGame = false;
                    this.fInPlay = true;
                    this.p1X = 400;
                    this.p1Y = 0;
                    this.p2X = 600;
                    this.p2Y = 0;
                    this.p1XV = 0;
                    this.p1YV = 0;
                    this.p2XV = 0;
                    this.p2YV = 0;
                    this.ballX = 500;
                    this.ballY = 400;
                    this.ballOldX = 500;
                    this.ballOldY = 400;
                    this.ballVX = 0;
                    this.ballVY = -this.ballVY;
                    this.p1Score = 0;
                    this.p2Score = 0;
                    this.promptMsg = "";
                    this.paint(this.getGraphics());
                    try {
                        Thread.sleep(100L);
                    }
                    catch (Exception v0) {}
                    this.gameThread = new Thread(this);
                    this.gameThread.start();
                    ** break;
                }
                break;
            }
            case 401: 
            case 403: {
                if (this.fCanChangeCol) {
                    switch (var1_1.key) {
                        case 83: 
                        case 115: {
                            do {
                                v1 = this.p1Col = this.p1Col != this.slimaryCols.length - 1 ? this.p1Col + 1 : 0;
                            } while (this.p1Col == this.p2Col);
                            this.drawScores();
                            this.repaint();
                            break;
                        }
                        case 87: 
                        case 119: {
                            do {
                                v2 = this.p1Col = this.p1Col == 0 ? this.slimaryCols.length - 1 : this.p1Col - 1;
                            } while (this.p1Col == this.p2Col);
                            this.drawScores();
                            this.repaint();
                            break;
                        }
                        case 75: 
                        case 107: 
                        case 1005: {
                            do {
                                v3 = this.p2Col = this.p2Col != this.slimaryCols.length - 1 ? this.p2Col + 1 : 0;
                            } while (this.p2Col == this.p1Col);
                            this.drawScores();
                            this.repaint();
                            break;
                        }
                        case 73: 
                        case 105: 
                        case 1004: {
                            do {
                                v4 = this.p2Col = this.p2Col == 0 ? this.slimaryCols.length - 1 : this.p2Col - 1;
                            } while (this.p1Col == this.p2Col);
                            this.drawScores();
                            this.repaint();
                            break;
                        }
                        case 54: {
                            this.fSuperSlime ^= true;
                            this.repaint();
                        }
                    }
                }
                if (this.fEndGame) ** break;
                switch (var1_1.key) {
                    case 83: 
                    case 115: {
                        this.fP1Sticky = true;
                        ** break;
                    }
                    case 75: 
                    case 107: 
                    case 1005: {
                        if (!this.worldCup) {
                            this.fP2Sticky = true;
                            ** break;
                        }
                        ** GOTO lbl159
                    }
                    case 88: 
                    case 120: {
                        this.fhold1 = true;
                        ** break;
                    }
                    case 77: 
                    case 109: {
                        this.fhold2 = true;
                        ** break;
                    }
                    case 65: 
                    case 97: {
                        this.p1XV = -this.SLIMEVEL;
                        ** break;
                    }
                    case 68: 
                    case 100: {
                        this.p1XV = this.SLIMEVEL;
                        ** break;
                    }
                    case 87: 
                    case 119: {
                        if (this.p1Y == 0) {
                            this.p1YV = this.JUMPVEL;
                            ** break;
                        }
                        ** GOTO lbl159
                    }
                    case 74: 
                    case 106: 
                    case 1006: {
                        if (!this.worldCup) {
                            this.p2XV = -this.SLIMEVEL;
                            ** break;
                        }
                        ** GOTO lbl159
                    }
                    case 76: 
                    case 108: 
                    case 1007: {
                        if (!this.worldCup) {
                            this.p2XV = this.SLIMEVEL;
                            ** break;
                        }
                        ** GOTO lbl159
                    }
                    case 73: 
                    case 105: 
                    case 1004: {
                        if (this.p2Y == 0 && !this.worldCup) {
                            this.p2YV = this.JUMPVEL;
                            ** break;
                        }
                        ** GOTO lbl159
                    }
                    case 66: 
                    case 98: {
                        this.toggleBuffering();
                        ** break;
                    }
                    case 32: {
                        this.mousePressed = true;
                        ** break;
                    }
                    default: {
                        return false;
                    }
                }
            }
            case 402: 
            case 404: {
                switch (var1_1.key) {
                    case 83: 
                    case 115: {
                        this.fP1Sticky = false;
                        ** break;
                    }
                    case 75: 
                    case 107: 
                    case 1005: {
                        this.fP2Sticky = false;
                        ** break;
                    }
                    case 88: 
                    case 120: {
                        this.fhold1 = false;
                        ** break;
                    }
                    case 77: 
                    case 109: {
                        this.fhold2 = false;
                        ** break;
                    }
                    case 65: 
                    case 97: {
                        if (this.p1XV < 0) {
                            this.p1XV = 0;
                            ** break;
                        }
                        ** GOTO lbl159
                    }
                    case 68: 
                    case 100: {
                        if (this.p1XV > 0) {
                            this.p1XV = 0;
                            ** break;
                        }
                        ** GOTO lbl159
                    }
                    case 74: 
                    case 106: 
                    case 1006: {
                        if (this.p2XV < 0 && !this.worldCup) {
                            this.p2XV = 0;
                            ** break;
                        }
                        ** GOTO lbl159
                    }
                    case 76: 
                    case 108: 
                    case 1007: {
                        if (this.p2XV <= 0 || this.worldCup) ** GOTO lbl159
                        this.p2XV = 0;
                        ** break;
                    }
                }
            }
        }
lbl159:
        // 36 sources

        return false;
    }

    public void init() {
        this.nWidth = this.size().width;
        this.nHeight = this.size().height;
        this.fEndGame = false;
        this.fInPlay = false;
        this.fPictureMode = true;
        this.fCanChangeCol = true;
        this.initStuff();
        this.promptMsg = "Click for options...";
        this.backBuffer = this.createImage(this.nWidth, this.nHeight);
        this.screen = this.getGraphics();
        this.screen.setFont(new Font(this.screen.getFont().getName(), 1, 15));
        this.image = this.getImage(this.getCodeBase(), "sdb.jpg");
    }

    public void initStuff() {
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

    private void p(String string) {
        System.out.println(string);
    }

    public void paint(Graphics graphics) {
        if (this.fPictureMode) {
            this.image.getHeight(this);
            graphics.drawImage(this.image, 0, 0, this);
        } else {
            this.nWidth = this.size().width;
            this.nHeight = this.size().height;
            this.screen.setColor(Color.blue);
            this.screen.fillRect(0, 0, this.nWidth, 4 * this.nHeight / 5);
            this.screen.setColor(Color.gray);
            this.screen.fillRect(0, 4 * this.nHeight / 5, this.nWidth, this.nHeight / 5);
            this.screen.setColor(Color.white);
            this.DrawGoals();
            this.drawScores();
        }
        if (!this.fInPlay && !this.fPictureMode) {
            this.DrawSlimers();
            this.drawButtons();
        }
        this.drawPrompt();
        if (!this.fInPlay && !this.fPictureMode) {
            FontMetrics fontMetrics = this.screen.getFontMetrics();
            this.screen.setColor(Color.white);
            if (this.fSuperSlime) {
                this.screen.drawString("Super Slime Dunk!", this.nWidth / 2 - fontMetrics.stringWidth("Super Slime Dunk!") / 2, this.nHeight / 2 - fontMetrics.getHeight());
            } else {
                this.screen.drawString("Slime Dunk Basketball!", this.nWidth / 2 - fontMetrics.stringWidth("Slime Dunk Basketball!") / 2, this.nHeight / 2 - fontMetrics.getHeight());
            }
            this.screen.setColor(Color.white);
            fontMetrics = this.screen.getFontMetrics();
            this.screen.drawString("http://slimedb.tripod.com", this.nWidth / 2 - fontMetrics.stringWidth("http://slimedb.tripod.com") / 2, this.nHeight / 2 + fontMetrics.getHeight() * 2);
        }
        this.flip();
    }

    private void promptBox(String string, String string2) {
        int n;
        FontMetrics fontMetrics = this.screen.getFontMetrics();
        int n2 = fontMetrics.stringWidth(string);
        int n3 = n2 > (n = fontMetrics.stringWidth(string2)) ? n2 : n;
        this.screen.setColor(Color.darkGray);
        this.screen.fillRect(this.nWidth / 2 - n3 / 2 - 20, this.nHeight * 2 / 5, n3 + 40, this.nHeight / 5);
        this.screen.setColor(Color.white);
        this.screen.drawString(string, this.nWidth / 2 - n2 / 2, this.nHeight * 9 / 20);
        this.screen.drawString(string2, this.nWidth / 2 - n / 2, this.nHeight * 11 / 20);
        this.flip();
    }

    public void run() {
        this.worldCupRound = 0;
        do {
            this.initStuff();
            this.replayStart = 0;
            this.replayPos = 0;
            this.scoringRun = 0;
            this.fP2Touched = false;
            this.fP1Touched = false;
            this.gameTime = 0L;
            this.startTime = System.currentTimeMillis();
            this.fEndGame = false;
            this.fCanChangeCol = false;
            this.mousePressed = false;
            this.gameTime = this.gameLength;
            this.fInPlay = true;
            this.fEndGame = false;
            if (this.worldCup) {
                this.paint(this.getGraphics());
                do {
                    this.p2Col = (int)(Math.random() * (double)this.slimaryCols.length / 4.0) + this.worldCupRound * this.slimaryCols.length / 4;
                } while (this.p1Col == this.p2Col);
                String string = String.valueOf(this.slimeColText[this.p1Col]) + " vs. " + this.slimeColText[this.p2Col];
                switch (this.worldCupRound) {
                    case 0: {
                        this.promptBox("Practice AI 1", string);
                        this.gameLength = 30000;
                        break;
                    }
                    case 1: {
                        this.promptBox("Practice AI 2", string);
                        this.gameLength = 120000;
                        break;
                    }
                    case 2: {
                        this.promptBox("Practice AI 3", string);
                        this.gameLength = 120000;
                        break;
                    }
                    case 3: {
                        this.promptBox("Practice AI 4", string);
                        this.gameLength = 300000;
                        break;
                    }
                }
                try {
                    Thread.sleep(4000L);
                }
                catch (Exception exception) {}
                this.repaint();
                this.flip();
            }
            while (this.gameTime > 0L || this.worldCup && this.worldCupRound > 0 && this.p1Score == this.p2Score) {
                this.gameTime = this.startTime + (long)this.gameLength - System.currentTimeMillis();
                if (this.gameTime < 0L) {
                    this.gameTime = 0L;
                }
                if (this.worldCup && !this.fExtraTime && this.gameTime <= 0L && this.worldCupRound > 0 && this.p1Score == this.p2Score) {
                    String string = this.p1Score == 0 ? " nil" : " " + this.p1Score;
                    this.promptBox("The score is " + this.slimeColText[this.p1Col] + string + ", " + this.slimeColText[this.p2Col] + string + ".", "And the game goes into extra time...");
                    try {
                        Thread.sleep(4000L);
                    }
                    catch (Exception exception) {}
                    this.repaint();
                    this.flip();
                    this.startTime += 30000L;
                    this.gameTime += 30000L;
                    this.fExtraTime = true;
                } else if (this.gameTime <= 0L && this.fExtraTime && !this.fGoldenGoal && this.p1Score == this.p2Score) {
                    this.fGoldenGoal = true;
                    String string = this.p1Score == 0 ? " nil" : " " + this.p1Score;
                    this.promptBox("The score is " + this.slimeColText[this.p1Col] + string + ", " + this.slimeColText[this.p2Col] + string + ", and the game goes into Sudden Death.", "The next player to score will win the game!");
                    try {
                        Thread.sleep(4000L);
                    }
                    catch (Exception exception) {}
                    this.repaint();
                    this.flip();
                }
                this.SaveReplayData();
                this.p1OldX = this.p1X;
                this.p1OldY = this.p1Y;
                this.p2OldX = this.p2X;
                this.p2OldY = this.p2Y;
                this.ballOldX = this.ballX;
                this.ballOldY = this.ballY;
                this.MoveSlimers();
                this.DrawSlimers();
                this.DrawGoals();
                this.DrawStatus();
                this.flip();
                this.p1TouchingGoal = this.p1X < 150 || this.p1X > 850 ? ++this.p1TouchingGoal : 0;
                this.p2TouchingGoal = this.p2X > 850 || this.p2X < 150 ? ++this.p2TouchingGoal : 0;
                if (this.fPlayOn) {
                    --this.playOnTicks;
                } else {
                    this.fPlayOn = this.checkScored();
                }
                if (this.playOnTicks == 0 || this.p1TouchingGoal > 60 || this.p2TouchingGoal > 60) {
                    long l = System.currentTimeMillis();
                    if (this.p1TouchingGoal > 60) {
                        ++this.p2Score;
                        this.promptMsg = String.valueOf(this.slimeColText[this.p1Col]) + " pinged for goal tending!";
                        this.p2X = 850;
                        this.p1X = 500;
                        this.ballX = 850;
                        this.ballY = 200;
                    } else if (this.p2TouchingGoal > 60) {
                        ++this.p1Score;
                        this.promptMsg = String.valueOf(this.slimeColText[this.p2Col]) + " pinged for goal tending!";
                        this.p2X = 500;
                        this.p1X = 150;
                        this.ballX = 150;
                        this.ballY = 200;
                    } else if (this.nScoreX < 500) {
                        if (this.scoreTouch > 500) {
                            this.points = 3;
                            this.p2Score += this.points;
                            this.promptMsg = String.valueOf(this.slimeColText[this.p2Col]) + " sinks the three!";
                        } else {
                            this.points = 2;
                            this.p2Score += this.points;
                            this.promptMsg = String.valueOf(this.slimeColText[this.p2Col]) + " Scores!";
                        }
                        this.p2X = 500;
                        this.p1X = 150;
                        this.ballX = 150;
                        this.ballY = 200;
                    } else {
                        if (this.scoreTouch < 500) {
                            this.points = 3;
                            this.p1Score += this.points;
                            this.promptMsg = String.valueOf(this.slimeColText[this.p1Col]) + " sinks the three!";
                        } else {
                            this.points = 2;
                            this.p1Score += this.points;
                            this.promptMsg = String.valueOf(this.slimeColText[this.p1Col]) + " Scores!";
                        }
                        this.p2X = 850;
                        this.p1X = 500;
                        this.ballX = 850;
                        this.ballY = 200;
                    }
                    this.drawPrompt();
                    this.drawPrompt("Click mouse for replay...", 1);
                    this.flip();
                    this.mousePressed = false;
                    if (this.gameThread != null) {
                        try {
                            Thread.sleep(2500L);
                        }
                        catch (InterruptedException interruptedException) {}
                    }
                    if (this.mousePressed) {
                        this.SaveReplayData();
                        this.DoReplay();
                    }
                    this.promptMsg = "";
                    this.drawPrompt();
                    this.playOnTicks = 10;
                    this.fPlayOn = false;
                    this.startTime += System.currentTimeMillis() - l;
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
                    this.repaint();
                }
                if (this.gameThread == null) continue;
                try {
                    if (this.fPlayOn) {
                        Thread.sleep(120L);
                        continue;
                    }
                    Thread.sleep(20L);
                }
                catch (InterruptedException interruptedException) {}
            }
            this.fEndGame = true;
            if (this.fPlayOn) {
                if (this.nScoreX < 500) {
                    this.points = this.lastTouch > 500 ? 3 : 2;
                    this.p2Score += this.points;
                    this.promptMsg = String.valueOf(this.slimeColText[this.p2Col]) + " scores at the buzzer!";
                } else {
                    this.points = this.lastTouch < 500 ? 3 : 2;
                    this.p1Score += this.points;
                    this.promptMsg = String.valueOf(this.slimeColText[this.p1Col]) + " scores at the buzzer!";
                }
                this.drawPrompt();
            } else {
                this.drawPrompt("And that's the final buzzer!", 0);
            }
            if (this.worldCup) {
                if (this.p1Score == this.p2Score) {
                    this.drawPrompt("It's a tie at full time, here at Slime Coliseum!", 1);
                    this.promptBox("You played well, but a draw is not enough.", "You have been eliminated.");
                    this.worldCup = false;
                    this.flip();
                } else if (this.p1Score >= this.p2Score) {
                    switch (this.worldCupRound) {
                        case 0: {
                            this.drawPrompt(String.valueOf(this.slimeColText[this.p1Col]) + " qualifies for the next AI!", 1);
                            break;
                        }
                        case 1: {
                            this.drawPrompt(String.valueOf(this.slimeColText[this.p1Col]) + " proceeds to the next AI!", 1);
                            break;
                        }
                        case 2: {
                            this.drawPrompt(String.valueOf(this.slimeColText[this.p1Col]) + " is through to the next AI!", 1);
                            break;
                        }
                        case 3: {
                            this.drawPrompt(String.valueOf(this.slimeColText[this.p1Col]) + " has defeated every AI!", 1);
                            break;
                        }
                    }
                    if (this.worldCupRound == 3) {
                        this.worldCup = false;
                        this.promptBox("You have beaten all the AIs!", "Now it's time for you to play a human!");
                    } else {
                        ++this.worldCupRound;
                    }
                } else {
                    switch (this.worldCupRound) {
                        case 0: 
                        case 1: {
                            this.promptBox("You have been eliminated.", "Goodbye.");
                            break;
                        }
                        case 2: {
                            this.promptBox("You have been knocked out of this practice session.", "You played well.");
                            break;
                        }
                        case 3: {
                            this.promptBox("You almost won.", "Are you satisfied with that?");
                            break;
                        }
                    }
                    this.worldCup = false;
                }
            } else if (this.p1Score == this.p2Score) {
                this.drawPrompt("It's a draw at full time, here at Slime Coliseum!", 1);
            } else if (this.p1Score < this.p2Score) {
                this.drawPrompt(String.valueOf(this.slimeColText[this.p2Col]) + " (" + this.p2Score + ")    def. " + this.slimeColText[this.p1Col] + " (" + this.p1Score + ")", 1);
            } else {
                this.drawPrompt(String.valueOf(this.slimeColText[this.p1Col]) + " (" + this.p1Score + ")    def. " + this.slimeColText[this.p2Col] + " (" + this.p2Score + ")", 1);
            }
            this.flip();
            try {
                Thread.sleep(5000L);
            }
            catch (InterruptedException interruptedException) {}
            this.initStuff();
        } while (this.worldCup);
        this.fCanChangeCol = true;
        this.fInPlay = false;
        this.repaint();
    }

    private boolean testButton(int n, int n2) {
        int n3 = 0;
        while (n3 < 5) {
            if (n > (2 * n3 + 1) * this.nWidth / 10 - this.nWidth / 12 && n < (2 * n3 + 1) * this.nWidth / 10 + this.nWidth / 12 && n2 > this.nHeight * 2 / 10 && n2 < this.nHeight * 3 / 10) {
                if (n3 == 4) {
                    this.gameLength = 120000;
                    this.worldCup = true;
                } else {
                    this.gameLength = (1 << n3) * 60000;
                    this.worldCup = false;
                }
                return true;
            }
            ++n3;
        }
        return false;
    }

    private void toggleBuffering() {
        if (this.doubleBuffered ^= true) {
            this.screen = this.backBuffer.getGraphics();
            this.screen.setFont(new Font(this.screen.getFont().getName(), 1, 15));
        } else {
            this.screen = this.getGraphics();
            this.screen.setFont(new Font(this.screen.getFont().getName(), 1, 15));
        }
        this.repaint();
    }
}
