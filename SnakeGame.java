
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.awt.geom.AffineTransform;


public class SnakeGame extends JPanel implements ActionListener, KeyListener {

    //defining images
    private Image greenAlive;
    private Image blueAlive; 
    private Image orangeAlive;
    private Image pinkAlive;
    private Image greenDead;
    private Image blueDead;
    private Image orangeDead;
    private Image pinkDead;
    private Image snakeHead;
    private Image deadHead;
    
    private Image apple;
    private Image orange;
    private Image blueberry;
    private Image strawberry;
    private Image food;

    private Image[] aliveHeads;
    private Image[] deadHeads;
    private Image[] foodImages;

    //initialize gameboard size and snake length, and appearance
    int row = 40;
    int col = 40;
    int snakeLength = 3;
    int maxSnakeLength = row * col;
    int random;
    String skinColour;

    //snake body, snakeX[0], snakeY[0] is the head of the snake
    int[] snakeX = new int[maxSnakeLength];
    int[] snakeY = new int[maxSnakeLength];
    
    //defining variables for food position and previous head position
    int foodX;
    int foodY;
    int prevHeadX;
    int prevHeadY;
    
    //game state variables
    boolean running = true;
    boolean isDead = false;
    int score = 0;
    char direction = 'R'; 
    char nextDirection = 'R';

    int tickCount = 0;
    int moveDelay = 6;

    Timer timer;

    /**
     * Constructor for SnakeGame class, allows us to create a new instance of SnakeGame when starting the program
     */
    
    public SnakeGame() {
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);
        requestFocusInWindow();

        try {
            //getting images 
            greenAlive = ImageIO.read(getClass().getResource("/images/snake_face.png"));
            greenDead = ImageIO.read(getClass().getResource("/images/deadsnakeupdated.png"));
            blueAlive = ImageIO.read(getClass().getResource("/images/blue_alive.png"));
            blueDead = ImageIO.read(getClass().getResource("/images/blue_dead.png"));
            orangeAlive = ImageIO.read(getClass().getResource("/images/orange_alive.png"));
            orangeDead = ImageIO.read(getClass().getResource("/images/orange_dead.png"));
            pinkAlive = ImageIO.read(getClass().getResource("/images/pink_alive.png"));
            pinkDead = ImageIO.read(getClass().getResource("/images/pink_dead.png"));
            
            orange = ImageIO.read(getClass().getResource("/images/orange.png"));
            strawberry = ImageIO.read(getClass().getResource("/images/strawberry.png"));
            blueberry = ImageIO.read(getClass().getResource("/images/blueberry.png"));
            apple = ImageIO.read(getClass().getResource("/images/apple_final.png"));
        
        } catch (IOException e) {
            e.printStackTrace();
        }
        initializeGame();
        timer = new Timer(16, this); //~60 fps
        timer.start();
    }

    /**
     * This method is called automatically by the Swing Timer on every tick.
     * 
     * It acts as the main game loop. While the game is still running, it updates the 
     * snake's direction, moves the snake, and checks for events such as collisions with
     * itself or walls, and collection of food.
     * 
     * After updating the game state, the screen is repainted each time.
     * 
     * @param e the ActionEvent triggered by the Timer
     */

    public void actionPerformed(ActionEvent e) {
        if(running) {
         
                tickCount++;

                if (tickCount >= moveDelay){
                    moveSnake();
                    tickCount = 0;
                }
                direction = nextDirection;
                checkBody();
                checkFood();
                checkWall();
        }
        repaint();
    }

    /**
     * This method paints the current game state onto the screen.
     * It is called automatically by Swing when a component needs to be redrawn. 
     * It clears the previous frame, enables smooth rendering, calculates the size
     * of each grid cell, and prepares the graphics context to draw components.
     * 
     * @param g the grgba(93, 189, 131, 1) context used to draw the component
     */

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); //smoother graphics
        
        // int width = getWidth()/col; //width of each cell in the grid in pixels
        // int height = getHeight()/row;
        int cellSize = Math.min(getWidth() / col, getHeight() / row);
        
        int gridWidth = cellSize * col;
        int gridHeight = cellSize * row;

        int offsetX = (getWidth() - gridWidth) / 2;
        int offsetY = (getHeight() - gridHeight) / 2;

        //food
        if(food != null) {
            g2d.drawImage(food, offsetX + foodX * cellSize, offsetY + foodY * cellSize, cellSize, cellSize, this);
        }

        //snake
        int headX = offsetX + snakeX[0] * cellSize;
        int headY = offsetY + snakeY[0] * cellSize;
        int buttX = offsetX + snakeX[snakeLength-1] * cellSize;
        int buttY = offsetY + snakeY[snakeLength-1] * cellSize;

        //rotating head
        AffineTransform oldTransform = g2d.getTransform();

        double angle = getRotationAngle();
        g2d.rotate(angle, headX + cellSize / 2.0, headY + cellSize / 2.0);
        g2d.drawImage(snakeHead, headX, headY, cellSize, cellSize, this);
        g2d.setTransform(oldTransform); //head
        
        g2d.setColor(Color.decode(skinColour));
        for (int i = 1; i < snakeLength; i++) {
            g2d.fillRect(offsetX + snakeX[i] * cellSize, offsetY + snakeY[i] * cellSize, cellSize, cellSize);
    
        }
        //perimeter
        g2d.setColor(Color.RED);
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRect(offsetX+1, offsetY+1, gridWidth-2, gridHeight-2);
        //score
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 20));
        g2d.drawString("Score: " + score, 10, 30);

        //game over
        if (!running) {
            g2d.setColor(Color.RED);
            g2d.setFont(new Font("Arial", Font.BOLD, 50));
            g2d.drawString("Game Over!", getWidth() / 2 - 150, getHeight() / 2);

            //replay
            g2d.setColor(Color.MAGENTA);
            g2d.setFont(new Font("Arial", Font.BOLD, 30));
            g2d.drawString("Press R to Replay", getWidth() / 2 - 150, getHeight() / 2 - 150);
        }
    }

    /**
     * This method moves the snake in the current direction that the head is facing, by shifting each segment one at a time which follows the head.
     */

    public void moveSnake() {
        prevHeadX = snakeX[0];
        prevHeadY = snakeY[0];
        
        for (int i = snakeLength-1; i > 0; i--) {
            snakeX[i] = snakeX[i - 1];
            snakeY[i] = snakeY[i - 1];
        }
        switch (direction) { //if direction = 'U', snakeY --1 etc
            case 'U':
                snakeY[0]--;
                break;
            case 'D':
                snakeY[0]++;
                break;
            case 'L':
                snakeX[0]--;
                break;
            case 'R':
                snakeX[0]++;
                break;
        }
    }

    /**
     * This method handles keybord input when a key is pressed. This method also handles exceptions to user input, checking to make sure the user is not inputting a direction opposite to the current one. A snake cannot go 180 degrees on the spot. 
     * 
     * It updates nextDirection, and prevents the snake from going 180 degrees
     * immediately. For example the snake cannot go right and then suddenly go left,
     * crashing into itself.
     * 
     * @param e the key event representing the key press
     */
    
    public void keyPressed(KeyEvent e) {
        if (!running) {
            if (e.getKeyCode() == KeyEvent.VK_R) {
                initializeGame();
            }
            return;
        }
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
                if (direction != 'D') nextDirection = 'U';
                break;
            case KeyEvent.VK_DOWN:
                if (direction != 'U') nextDirection = 'D';
                break;
            case KeyEvent.VK_LEFT:
                if (direction != 'R') nextDirection = 'L';
                break;
            case KeyEvent.VK_RIGHT:
                if (direction != 'L') nextDirection = 'R';
                break;
        }
    }
    /**
     * This method is required by the KeyListener interface but is not used in this implementation.
     */

    @Override
    public void keyReleased(KeyEvent e) {
    }

    /**
     * This method is required by the KeyListener interface but is not used in this implementation.
     */

    @Override
    public void keyTyped(KeyEvent e) {
    }
    
    /**
     * This method is called to initialize or reset the game state, acting as a default setup for a new game ensuring a standard experience.
     */
    public void initializeGame() {
        snakeLength = 6;
        snakeHead = greenAlive;
        score = 0;
        direction = 'R';
        nextDirection = 'R';
        running = true;

        for(int i =0; i < snakeLength; i++) {
            snakeX[i] = col / 2 - i;
            snakeY[i] = row / 2;
        }
        spawnFood();
        if(timer != null) {
            timer.setDelay(16);
        }
        changeSkin();
    }

    /**
     * This method spawns food in a random place on the frame, and stops the food from spawning on
     * top of the snake.
     */
    
    public void spawnFood()
    {
        boolean onSnake = true;

        while (onSnake)
        {
            onSnake = false;
            foodX = Randomizer.nextInt(0,col-1);
            foodY = Randomizer.nextInt(0,row-1);

            for (int i = 0; i < snakeLength; i++)
            {
                if(foodX == snakeX[i] && foodY == snakeY[i])
                {
                    onSnake = true;
                    break;
                }
            }
        }
        changeFood();
    }

    /**
     * This method checks if the snake head is touching the food, in which case the snake 
     * length increases, score is increased, a new food is spawned in a random location, and 
     * the timer delay is reduced, meaning faster ticks or faster game speed.
     */
    
    public void checkFood()
    {
        if (snakeX[0] == foodX && snakeY[0] == foodY) {
            snakeX[snakeLength] = snakeX[snakeLength - 1];
            snakeY[snakeLength] = snakeY[snakeLength - 1];
            snakeLength++;
            score+=10;
            moveDelay = Math.max(2, moveDelay - 1);
            spawnFood();
        }  
    }


    /**
     * This method checks if the snake head is touching the wall. 
     * If it is, the snake dies and the game ends, giving the player an option to restart. 
     */
    
    public void checkWall()
    {
        if (snakeX[0] <= 0 || snakeX[0] >= col-1 || snakeY[0] <= 0 || snakeY[0] >= row-1)
        {
            snakeDead();
            return;
        }
    }

    /**
     * This method checks if the snake head is touching any part of its own body. 
     * If it is, the game ends and the snake dies, and the user is given an option to restart. 
     */
    
    public void checkBody()
    {
        for (int i = 1; i < snakeLength; i++)
        {
            if (snakeX[0] == snakeX[i] && snakeY[0] == snakeY[i])
            {
                snakeX[0] = prevHeadX;
                snakeY[0] = prevHeadY;
                snakeDead();
                return;
            }
        }
    }

    /**
     * This method calculates the rotation angle for the snake head based on its direction. This angle is then used to rotate the head image, making the head rotate with the direction. 
     * 
     * @return the rotation angle in radians
     */
    public double getRotationAngle() {
        switch (direction) {
            case 'U':
                return Math.PI * 0.5; 
            case 'D':
                return Math.PI * 1.5; 
            case 'L':
                return 0; 
            case 'R':
            default:
                return Math.PI; 
        }
    }

    /**
     * This method can be called when the snake dies and updated the boolean running to false,
     * and switches visual of snake head to dead head image.
     */

    public void snakeDead()
    {
        if (!running)
            return; //this prevents the death logic from running more than once
        running = false;
        snakeHead = deadHead;
    }
    
    /**
     * This method randomly changes the skin colour of the head, as well as the body. 
     */

    public void changeSkin()
    {
        random = Randomizer.nextInt(4);
        if (random == 1)
        {
            skinColour = "#00b549";
            snakeHead = greenAlive;
            deadHead = greenDead;
        }
        else if (random == 2)
        {
            skinColour = "#ff7bac";
            snakeHead = pinkAlive;
            deadHead = pinkDead;
        }
        else if (random == 3)
        {
            skinColour = "#29abe2";
            snakeHead = blueAlive;
            deadHead = blueDead;
        }
        else
        {
            skinColour = "#f7931e";
            snakeHead = orangeAlive;
            deadHead = orangeDead;
        }
    }
    /**
     * This method randomly changes the food image to one of four options. 
     */
    public void changeFood()
    {
        random = Randomizer.nextInt(4);

        if (random == 1)
            food = apple;
        else if (random == 2)
            food = orange;
        else if (random == 3)
            food = strawberry;
        else
            food = blueberry;
    }

    public static void main(String[] args)
    {
        JFrame frame = new JFrame("Snake Game");
        SnakeGame game = new SnakeGame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(true);
        frame.add(game);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setVisible(true);
        game.requestFocus();
        game.requestFocusInWindow();

        System.out.println("end");
    }
}