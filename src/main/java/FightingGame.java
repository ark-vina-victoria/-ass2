import java.awt.event.KeyEvent;
import java.awt.Color;

public class FightingGame extends GameEngine {
    private Fighter player1;
    private Fighter player2;

    private enum GameState { PLAYING, GAME_OVER }
    private GameState gameState;
    private String winnerText = "";
    private boolean[] keysPressed = new boolean[256];

    @Override
    public void init() {
        setWindowSize(800, 600);

        player1 = new Fighter(100, 500 - 80, Color.BLUE);
        player2 = new Fighter(600, 500 - 80, Color.ORANGE);

        gameState = GameState.PLAYING;
    }

    @Override
    public void update(double dt) {
        if (gameState != GameState.PLAYING) return;

        player1.update(dt);
        player2.update(dt);
        checkPlayerMove();
        if (player1.isAttacking() && player1.checkAttackCollision(player2)) {
            player2.takeDamage(5); // 每次攻击造成5点伤害
        }
        if (player2.isAttacking() && player2.checkAttackCollision(player1)) {
            player1.takeDamage(5);
        }

        // 检测游戏结束
        checkGameOver();
    }

    // 渲染游戏画面
    @Override
    public void paintComponent() {
        // 清空背景（黑色）
        changeBackgroundColor(0, 0, 0);
        clearBackground(width(), height());

        if (gameState == GameState.PLAYING) {
            // 绘制角色
            player1.draw(this);
            player2.draw(this);

            // 绘制游戏信息
            drawText(300, 50, "fighting games", "Arial", 30);
            drawText(50, 50, "P1: WASD J攻击", "Arial", 16);
            drawText(550, 50, "P2: 方向键移动 K攻击", "Arial", 16);
        } else {
            // 绘制游戏结束画面
            changeColor(Color.WHITE);
            drawBoldText(250, 300, winnerText, "Arial", 40);
            drawText(300, 400, "按R重新开始", "Arial", 20);
        }
    }

    private void checkPlayerMove() {
        // 玩家1：W(上) S(下) A(左) D(右) J(攻击)
        player1.setState(Fighter.State.IDLE);
        if (keysPressed[KeyEvent.VK_A]) {
            player1.setState(Fighter.State.WALK_LEFT);
        }
        if (keysPressed[KeyEvent.VK_D]) {
            player1.setState(Fighter.State.WALK_RIGHT);
        }
        if (keysPressed[KeyEvent.VK_W]) {
            player1.setState(Fighter.State.JUMP);
        }

        // 玩家2：↑(上) ↓(下) ←(左) →(右) K(攻击)
        if (keysPressed[KeyEvent.VK_UP]) {
            player2.setState(Fighter.State.JUMP);
        }
        if (keysPressed[KeyEvent.VK_LEFT]) {
            player2.setState(Fighter.State.WALK_RIGHT);
        }
        if (keysPressed[KeyEvent.VK_RIGHT]) {
            player2.setState(Fighter.State.WALK_LEFT);
        }
    }
    // 键盘输入处理
    @Override
    public void keyPressed(KeyEvent e) {
        if (gameState == GameState.GAME_OVER) {
            if (e.getKeyCode() == KeyEvent.VK_R) {
                resetGame();
            }
            return;
        }

        int keyCode = e.getKeyCode();
        // 防止键码越界（数组长度256）
        if (keyCode >= 0 && keyCode < 256) {
            keysPressed[keyCode] = true;
        }

        if (keyCode == KeyEvent.VK_J) {
            player1.attack();
        }
        if (keyCode == KeyEvent.VK_K) {
            player2.attack();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int keyCode = e.getKeyCode();
        // 防止键码越界
        if (keyCode >= 0 && keyCode < 256) {
            keysPressed[keyCode] = false;
        }
    }

    // 检测游戏结束
    private void checkGameOver() {
        if (player1.getHealth() <= 0) {
            gameState = GameState.GAME_OVER;
            winnerText = "玩家2胜利！";
        } else if (player2.getHealth() <= 0) {
            gameState = GameState.GAME_OVER;
            winnerText = "玩家1胜利！";
        }
    }

    // 重置游戏
    private void resetGame() {
        player1 = new Fighter(100, 500 - 80, Color.BLUE);
        player2 = new Fighter(600, 500 - 80, Color.ORANGE);
        gameState = GameState.PLAYING;
        winnerText = "";
    }

    // 启动游戏
    public static void main(String[] args) {
        // 创建游戏实例，帧率60
        createGame(new FightingGame(), 60);
    }
}