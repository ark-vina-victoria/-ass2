import java.awt.*;

public class Fighter {
    // 角色状态
    public enum State { IDLE, WALK_LEFT, WALK_RIGHT, JUMP, ATTACK, HURT, DEAD }

    // 基础属性
    private double x, y;          // 坐标
    private double speedx = 5 ,speedy=0;     // 移动速度
    private int health = 100;     // 生命值
    private State currentState;   // 当前状态
    private Color color;          // 角色渲染颜色
    private boolean isFacingRight = true; // 朝向
    private double gravity =0.98 ;

    // 攻击相关
    private boolean isAttacking = false;
    private long attackStartTime = 0;
    private final long attackDuration = 300; // 攻击持续时间(ms)

    // 碰撞盒
    private final double width = 40;
    private final double height = 80;

    public Fighter(double x, double y, Color color) {
        this.x = x;
        this.y = y;
        this.color = color;
        this.currentState = State.IDLE;
    }

    // 更新角色状态（每一帧调用）
    public void update(double dt) {
        // 处理攻击状态超时
        if (isAttacking) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - attackStartTime > attackDuration) {
                isAttacking = false;
                currentState = State.IDLE;
            }
        }

        // 根据状态更新位置
        switch (currentState) {
            case WALK_LEFT:
                speedx = -5;
                isFacingRight = false;
                break;
            case WALK_RIGHT:
                speedx = 5;
                isFacingRight = true;
                break;
            case JUMP:
                speedy = 10;
                if (y < 100) currentState = State.IDLE;
                break;
            default:
                speedx = 0;
                break;
        }
        x += speedx;
        if(y <= 100){
            speedy = 0;
            y = 100;
        }else{
            speedy -= gravity;
            y -= speedy;
        }

        // 边界检测
        if (x < 0) x = 0;
        if (x > 800 - width) x = 800 - width;
        if (y > 500 - height) y = 500 - height;
    }

    // 渲染角色
    public void draw(GameEngine engine) {
        // 绘制角色主体
        engine.changeColor(color);
        engine.drawSolidRectangle(x, y, width, height);

        // 绘制朝向标识（小三角）
        engine.changeColor(Color.BLACK);
        double triangleX = isFacingRight ? x + width - 10 : x + 10;
        engine.drawSolidCircle(triangleX, y + 20, 5);

        // 绘制攻击判定框（攻击时显示）
        if (isAttacking) {
            engine.changeColor(Color.RED);
            double attackBoxX = isFacingRight ? x + width : x - 20;
            engine.drawRectangle(attackBoxX, y + 10, 20, 40);
        }

        // 绘制血条
        drawHealthBar(engine);
    }

    // 绘制血条
    private void drawHealthBar(GameEngine engine) {
        // 血条背景
        engine.changeColor(Color.GRAY);
        engine.drawSolidRectangle(x, y - 10, width, 5);
        // 血条进度
        engine.changeColor(health > 30 ? Color.GREEN : Color.RED);
        engine.drawSolidRectangle(x, y - 10, (width * health) / 100, 5);
    }

    // 攻击方法
    public void attack() {
        if (!isAttacking && currentState != State.HURT && currentState != State.DEAD) {
            isAttacking = true;
            currentState = State.ATTACK;
            attackStartTime = System.currentTimeMillis();
        }
    }

    // 受击方法
    public void takeDamage(int damage) {
        if (currentState != State.DEAD) {
            health -= damage;
            currentState = State.HURT;
            if (health <= 0) {
                health = 0;
                currentState = State.DEAD;
            }
            // 受击硬直（简化）
            new Thread(() -> {
                try {
                    Thread.sleep(200);
                    if (currentState == State.HURT) currentState = State.IDLE;
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        }
    }

    // 检测攻击碰撞
    public boolean checkAttackCollision(Fighter target) {
        if (!isAttacking) return false;

        // 攻击判定盒
        double attackX1 = isFacingRight ? x + width : x - 20;
        double attackX2 = attackX1 + 20;
        double attackY1 = y + 10;
        double attackY2 = attackY1 + 40;

        // 目标碰撞盒
        double targetX1 = target.x;
        double targetX2 = target.x + target.width;
        double targetY1 = target.y;
        double targetY2 = target.y + target.height;

        // 轴对齐包围盒（AABB）碰撞检测
        return (attackX1 < targetX2 && attackX2 > targetX1 &&
                attackY1 < targetY2 && attackY2 > targetY1);
    }

    // 状态控制方法
    public void setState(State state) {
        if (currentState != State.ATTACK && currentState != State.HURT && currentState != State.DEAD) {
            this.currentState = state;
        }
    }

    // Getter
    public State getCurrentState() { return currentState; }
    public boolean isAttacking() { return isAttacking; }
    public int getHealth() { return health; }
}