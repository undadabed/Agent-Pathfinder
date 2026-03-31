import java.util.ArrayList;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.Scanner;
import java.util.Stack;



class Node implements Comparable<Node> {
    int f_value;
    int g_value = 0;
    int h_value;
    int x;
    int y;
    Node prev = null;

    Node(int x, int y) {
        this.x =x; 
        this.y =y; 
    }

    Node(int x, int y, int g_value, int h_value, Node prev) {
        this.x =x; 
        this.y =y;
        this.g_value = g_value;
        this.h_value = h_value;
        this.f_value = g_value + h_value; 
        this.prev = prev; 
    }

    public int compareTo(Node node) {
        int ret = Integer.compare(this.f_value, node.f_value); //takes lowest f value 
        ret = ret == 0 ? Integer.compare(node.g_value, this.g_value) : ret; //takes highest g value in case of tie. 
        return ret; 
    }

    @Override
    public boolean equals(Object node) {
        if(node == null) {
            return false; 
        }

        if(node instanceof Node) {
            Node n = (Node) node; 
            if(this.x == n.x && this.y == n.y) {
                return true; 
            }
        }
        return false; 
    }

    public String toString() {
        return "(" + this.x + "," + this.y + ") f: " + this.f_value; 
    }

}

public class App {

    static int n = 101;
    static int[][] H;

    public static void main(String[] args) throws Exception {

        //the type of aStar Algorithm, 1 = forward, 2 = backwards, 3 = adaptive
        Scanner sc = new Scanner(System.in);
        System.out.println("Please pick the algorithm you want to use. 1 = forward, 2 = backward, 3 = adaptive");
        int aStarType = sc.nextInt();
        System.out.println("Please pick how many times you would like to run the algorithm");
        int runs = sc.nextInt();
        sc.close();

        long startTime = System.currentTimeMillis();

        //for loop if needed
        for(int gridCount = 0; gridCount < runs; gridCount++) {

        // create the two grids
        int[][] knownGrid = new int[n][n];
        int[][] currentKnownGrid = new int[n][n];

        int agent_x = 0; 
        int agent_y = 0; 
        int s_x = n-1; 
        int s_y = n-1; 

        //generate the grid values
        generateGrid(knownGrid, currentKnownGrid, n, s_x, s_y);

        //Testing given case
        /* agent_x = 4;
         agent_y = 2;
         for (int i = 0; i < n; i++) {
             for (int j = 0; j < n; j++) {
                 knownGrid[i][j] = 0;
        }
        }
        knownGrid[2][2] = 1;
        knownGrid[3][2] = 1;
        knownGrid[4][3] = 1;
        */

        //Since the graph is in place, search around the currentKnownGrid to learn the agents surroundings. 
        search(knownGrid, currentKnownGrid, agent_x, agent_y);

        //Grids before begining. 
        System.out.println("The actual grid:");
        printGrid(knownGrid);
        System.out.println("The currently known grid:");
        printGrid(currentKnownGrid);

        if(aStarType == 1) {

            Node shortestAssumedPath = aStar(knownGrid, currentKnownGrid, s_x, s_y, agent_x, agent_y);

            if(shortestAssumedPath == null) {
                System.out.println("Could not make a single move, no path possible.");
                ///return; 
                continue; 
            }   

            //now get the path in reverse
            Stack<Node> stack = reversePath(shortestAssumedPath); 

                //System.out.println("Current known Graph");
                //printGrid(currentKnownGrid);

            while(!stack.isEmpty()) {

                //pop the next item
                Node nextMove = stack.pop(); 
                    //System.out.println("Next Index : (" + nextMove.x + ","+nextMove.y + ")");

                //If the next move is possible, then move and check if it reached the goal state.
                if(knownGrid[nextMove.x][nextMove.y] != 1) {

                    //System.out.println("Moved Succesfully");
                    //move the agent over to the new position
                    knownGrid[agent_x][agent_y] = 0; 
                    currentKnownGrid[agent_x][agent_y] = 0; 

                    agent_x = nextMove.x; 
                    agent_y = nextMove.y; 

                    knownGrid[agent_x][agent_y] = 2; 
                    currentKnownGrid[agent_x][agent_y] = 2; 

                    //search the surroundings and add new information to currentKnownGrid. 
                    search(knownGrid, currentKnownGrid, agent_x, agent_y);                

                        //printGrid(currentKnownGrid);

                    //check if it is at the goal state
                    if(agent_x == s_x && agent_y == s_y) {
                        System.out.println("Agent in goal state, knowledge agent gained: \n");
                        printGrid(currentKnownGrid);
                        ///return;  
                        break; 
                    }


                }
                //next move not possible, call A* again and find a new path with the gained knowledge. 
                else{
                    System.out.println("Agent was blocked at (" + agent_x + "," + agent_y + ") while moving to (" + nextMove.x + "," + nextMove.y + "), now finding a new best path.");
                    
                    Node newShortestPathAssumed = aStar(knownGrid, currentKnownGrid, s_x, s_y, agent_x, agent_y); 

                    if(newShortestPathAssumed == null ) {
                        System.out.println("No path possible, knowledge agent gained: \n");
                        printGrid(currentKnownGrid);
                        ///return; 
                        break; 
                    }
                    
                    //set the new stack. 
                    stack = reversePath(newShortestPathAssumed);
                    
                }


            }

        }

        //backwards A*, will search from target to agent, main difference is that it does not require a stack since path is already backwards. 
        if(aStarType == 2) {
            Node shortestAssumedPath = aStarBackwards(knownGrid, currentKnownGrid, s_x, s_y, agent_x, agent_y);

            //use to iterate through the path, no stack needed since the path is already backwards. 
            Node nextMove = shortestAssumedPath; 

            //if no path is possible then output it. 
            if(nextMove == null) {
                System.out.println("Could not make a single move, no path possible.");
            }

            while(nextMove != null) {
            
                    //System.out.println("Next Index : (" + nextMove.x + ","+nextMove.y + ")");

                //If the next move is possible, then move and check if it reached the goal state.
                if(knownGrid[nextMove.x][nextMove.y] != 1) {

                        //System.out.println("Moved Succesfully");
                    //move the agent over to the new position
                    knownGrid[agent_x][agent_y] = 0; 
                    currentKnownGrid[agent_x][agent_y] = 0; 

                    agent_x = nextMove.x; 
                    agent_y = nextMove.y; 

                    knownGrid[agent_x][agent_y] = 2; 
                    currentKnownGrid[agent_x][agent_y] = 2; 

                    //search the surroundings and add new information to currentKnownGrid. 
                    search(knownGrid, currentKnownGrid, agent_x, agent_y);                

                        //printGrid(currentKnownGrid);

                    //check if it is at the goal state
                    if(agent_x == s_x && agent_y == s_y) {
                        System.out.println("Agent in goal state, knowledge agent gained: \n");
                        printGrid(currentKnownGrid);
                        ///return;  
                        break; 
                    }

                    nextMove = nextMove.prev;
                }
                //next move not possible, call A* again and find a new path with the gained knowledge. 
                else{
                    System.out.println("Agent was blocked at (" + agent_x + "," + agent_y + ") while moving to (" + nextMove.x + "," + nextMove.y + "), now finding a new best path.");
                    
                    Node newShortestPathAssumed = aStarBackwards(knownGrid, currentKnownGrid, s_x, s_y, agent_x, agent_y); 

                    if(newShortestPathAssumed == null ) {
                        System.out.println("No path possible, knowledge agent gained: \n");
                        printGrid(currentKnownGrid);
                        ///return; 
                        break; 
                    }
                    //set the path
                    nextMove = newShortestPathAssumed;
                }
                
            }


        }
        if (aStarType == 3) {
            // Create a 2d array for the heuristics and initialize them all to manhattan distance
            H = new int[n][n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    H[i][j] = Math.abs(i-s_x) + Math.abs(j-s_y);
                }
            }
            adaptiveSearch(knownGrid, currentKnownGrid, agent_x, agent_y);
            // Find the shortestAssumedPath
            Node shortestAssumedPath = adaptiveAStar(knownGrid, currentKnownGrid, s_x, s_y, agent_x, agent_y);
            if (shortestAssumedPath == null) {
                System.out.println("Could not make a single move, no path possible.");
                continue; 
            }

            // Set ggoal equal to the g value of the goal
            int ggoal = shortestAssumedPath.g_value;
            Stack<Node> stack = adaptiveReversePath(shortestAssumedPath, ggoal);

            while(!stack.isEmpty()) {

                //pop the next item
                Node nextMove = stack.pop(); 
                    //System.out.println("Next Index : (" + nextMove.x + ","+nextMove.y + ")");

                //If the next move is possible, then move and check if it reached the goal state.
                if(knownGrid[nextMove.x][nextMove.y] != 1) {

                        //System.out.println("Moved Succesfully");
                    //move the agent over to the new position
                    knownGrid[agent_x][agent_y] = 0; 
                    currentKnownGrid[agent_x][agent_y] = 0; 

                    agent_x = nextMove.x; 
                    agent_y = nextMove.y; 

                    knownGrid[agent_x][agent_y] = 2; 
                    currentKnownGrid[agent_x][agent_y] = 2; 

                    //search the surroundings and add new information to currentKnownGrid. 
                    adaptiveSearch(knownGrid, currentKnownGrid, agent_x, agent_y); 

                    //update the Heuristic matrix 
                    //System.out.println("Current Heuristic Matrix:");
                    //    for (int i = 0; i < n; i++) {
                    //        for (int j = 0; j < n; j++) {
                    //            System.out.printf("%5d", H[i][j]);
                    //        }
                    //        System.out.println();
                    //    }

                        //printGrid(currentKnownGrid);

                    //check if it is at the goal state
                    if(agent_x == s_x && agent_y == s_y) {
                        System.out.println("Agent in goal state, knowledge agent gained: \n");
                        printGrid(currentKnownGrid);
                        System.out.println("Current Heuristic Matrix: \n");
                        for (int i = 0; i < n; i++) {
                            for (int j = 0; j < n; j++) {
                                System.out.printf("%5d", H[i][j]);
                            }
                            System.out.println();
                        }
                        break;
                    }


                }
                //next move not possible, call A* again and find a new path with the gained knowledge. 
                else{
                    System.out.println("Agent was blocked at (" + agent_x + "," + agent_y + ") while moving to (" + nextMove.x + "," + nextMove.y + "), now finding a new best path.");
                    
                    Node newShortestPathAssumed = adaptiveAStar(knownGrid, currentKnownGrid, s_x, s_y, agent_x, agent_y); 

                    if(newShortestPathAssumed == null ) {
                        System.out.println("No path possible.");
                        break;
                    }

                    //Update ggoal
                    ggoal = newShortestPathAssumed.g_value;
                    H[agent_x][agent_y] = ggoal;
                    //set the new stack. 
                    stack = adaptiveReversePath(newShortestPathAssumed, ggoal);
                    
                }

            }
        }


        } //for loop ends
        long endTime = System.currentTimeMillis();
        System.out.println("That took " + (endTime - startTime)/1000 + " seconds");

        
    }

    public static Stack<Node> adaptiveReversePath(Node path, int ggoal) {
        Stack<Node> stack = new Stack<>(); 
        for(Node crnt = path; crnt.prev != null; crnt = crnt.prev) {
            H[crnt.x][crnt.y] = ggoal - crnt.g_value;
            stack.push(crnt); 
        }
        return stack; 
    }

    public static void adaptiveSearch(int[][] knownGrid, int[][] currentKnownGrid, int agent_x, int agent_y) {

        adaptiveLearn(H, knownGrid, currentKnownGrid, agent_x-1, agent_y);
        adaptiveLearn(H, knownGrid, currentKnownGrid, agent_x+1, agent_y);
        adaptiveLearn(H, knownGrid, currentKnownGrid, agent_x, agent_y-1);
        adaptiveLearn(H, knownGrid, currentKnownGrid, agent_x, agent_y+1);
 
     }

     public static void adaptiveLearn(int[][] H, int[][] knownGrid, int[][] currentKnownGrid, int x, int y) {
        if(x >= 0 && x <= currentKnownGrid.length -1 && y >= 0 && y <= currentKnownGrid[0].length-1 && knownGrid[x][y] == 1) {
            currentKnownGrid[x][y] = 1;
            H[x][y] = 9999;
        }
    }

    public static Node adaptiveAStar(int[][] knownGrid, int[][] currentKnownGrid, int s_x, int s_y, int agent_x, int agent_y) {
        //create the node for the agent. 
        Node agent = new Node(agent_x,  agent_y, 0,  H[agent_x][agent_y], null);
        //create the closed and open list and add the agent. 
        ArrayList<Node> closedList = new ArrayList<>(); 
        PriorityQueue<Node> openList = new PriorityQueue<>();
        openList.add(agent);

        while (openList.size() != 0) {

            Node crntNode = openList.poll();
            closedList.add(crntNode); 
                //System.out.println( crntNode.toString() + " is the lowest f_value");
            // look at neighbors, if are not closed, blocked, and exist then add them to the open list with their values.
            Node ret = adaptiveCreateNeighbor(currentKnownGrid, crntNode, s_x, s_y, openList, closedList); 
            if(ret != null) {
                System.out.println("Target has been found from agent and a path is known");
                for(Node crnt = ret; crnt != null; crnt= crnt.prev) {
                    System.out.print(crnt.toString() + " <- "); 
                }
                System.out.println(" The Path \n");
                printGridWithPath(currentKnownGrid, ret.prev, agent_x, agent_y);
                //System.out.println("Remainding open list: " + openList);

                return ret; 
            }
        }

        // if loop exits without returning, then no path is possible
            //System.out.println("The s state was never found.");
        return null;
    }
    
    //should determine if target is found ? 
    public static Node adaptiveCreateNeighbor(int[][] currentKnownGrid, Node crntNode, int agent_x, int agent_y, PriorityQueue<Node> openList, ArrayList<Node> closedList) {

        // System.out.println("\n" + closedList + " The closed list\n" );
        
        if(isValidIndex(currentKnownGrid, crntNode.x + 1, crntNode.y)) {
            
            Node newNode = new Node(crntNode.x + 1, crntNode.y, crntNode.g_value+1, H[agent_x][agent_y], crntNode); 

            if(newNode.x == agent_x && newNode.y == agent_y) {
                return newNode; 
            }

            if(!closedList.contains(newNode) && !openList.contains(newNode)) {
                openList.add(newNode); 
                //System.out.println("South ADDED, (" + newNode.x + "," + newNode.y + ")");
            }
        }
        
        if(isValidIndex(currentKnownGrid, crntNode.x - 1, crntNode.y)) {
            Node newNode = new Node(crntNode.x - 1, crntNode.y, crntNode.g_value+1, H[agent_x][agent_y], crntNode); 

            if(newNode.x == agent_x && newNode.y == agent_y) {
                return newNode; 
            }

            if(!closedList.contains(newNode) && !openList.contains(newNode)) {
                openList.add(newNode); 
                //System.out.println("North ADDED, (" + newNode.x + "," + newNode.y + ")");
            }
        }

        if(isValidIndex(currentKnownGrid, crntNode.x, crntNode.y + 1)) {
            Node newNode = new Node(crntNode.x, crntNode.y+1, crntNode.g_value+1, H[agent_x][agent_y], crntNode); 

            if(newNode.x == agent_x && newNode.y == agent_y) {
                return newNode; 
            }

            if(!closedList.contains(newNode)  && !openList.contains(newNode)) {
                openList.add(newNode); 
                //System.out.println("East ADDED, (" + newNode.x + "," + newNode.y + ")");
            }
        }

        if(isValidIndex(currentKnownGrid, crntNode.x, crntNode.y - 1)) {
            Node newNode = new Node(crntNode.x, crntNode.y-1, crntNode.g_value+1, H[agent_x][agent_y], crntNode); 

            if(newNode.x == agent_x && newNode.y == agent_y) {
                return newNode; 
            }

            if(!closedList.contains(newNode)  && !openList.contains(newNode)) {
                openList.add(newNode); 
                //System.out.println("West ADDED, (" + newNode.x + "," + newNode.y + ")");
            }
        }
        
        return null; 

    }

    //will add path to stack in order to reverse it and will also not add the first item since the agent is already at that position. 
    public static Stack<Node> reversePath(Node path) {
        Stack<Node> stack = new Stack<>(); 
        for(Node crnt = path; crnt.prev != null; crnt = crnt.prev) {
            stack.push(crnt); 
        }
        return stack; 
    }

    public static void search(int[][] knownGrid, int[][] currentKnownGrid, int agent_x, int agent_y) {

       learn(knownGrid, currentKnownGrid, agent_x-1, agent_y);
       learn(knownGrid, currentKnownGrid, agent_x+1, agent_y);
       learn(knownGrid, currentKnownGrid, agent_x, agent_y-1);
       learn(knownGrid, currentKnownGrid, agent_x, agent_y+1);

    }

    public static void learn(int[][] knownGrid, int[][] currentKnownGrid, int x, int y) {
        if(x >= 0 && x <= currentKnownGrid.length -1 && y >= 0 && y <= currentKnownGrid[0].length-1 && knownGrid[x][y] == 1) {
            currentKnownGrid[x][y] = 1; 
        }
    }

    public static Node aStar(int[][] knownGrid, int[][] currentKnownGrid, int s_x, int s_y, int agent_x, int agent_y) {

        //create the node for the agent. 
        Node agent = new Node(agent_x,  agent_y, 0,  Math.abs( agent_x - s_x ) + Math.abs( agent_y - s_y ), null);
        //create the closed and open list and add the agent. 
        ArrayList<Node> closedList = new ArrayList<>(); 
        PriorityQueue<Node> openList = new PriorityQueue<>();
        openList.add(agent);

        while (openList.size() != 0) {

            Node crntNode = openList.poll();
            closedList.add(crntNode); 
                //System.out.println( crntNode.toString() + " is the lowest f_value");
            // look at neighbors, if are not closed, blocked, and exist then add them to the open list with their values.
            Node ret = createNeighbor(currentKnownGrid, crntNode, s_x, s_y, openList, closedList); 
            if(ret != null) {
                System.out.println("Target has been found from agent and a path is known");
                for(Node crnt = ret; crnt != null; crnt= crnt.prev) {
                    System.out.print(crnt.toString() + " <- "); 
                }
                System.out.println(" The Path \n");
                printGridWithPath(currentKnownGrid, ret.prev, agent_x, agent_y);
                //System.out.println("Remainding open list: " + openList);

                return ret; 
            }
        }

        // if loop exits without returning, then no path is possible
            //System.out.println("The s state was never found.");
        return null; 
    }

    public static Node aStarBackwards(int[][] knownGrid, int[][] currentKnownGrid, int s_x, int s_y, int agent_x, int agent_y) {

        //create the node for the target. 
        Node target = new Node(s_x,  s_y, 0,  Math.abs( agent_x - s_x ) + Math.abs( agent_y - s_y ), null);
        //create the closed and open list and add the target. 
        ArrayList<Node> closedList = new ArrayList<>(); 
        PriorityQueue<Node> openList = new PriorityQueue<>();
        openList.add(target);

        while (openList.size() != 0) {

            Node crntNode = openList.poll();
            closedList.add(crntNode); 
                //System.out.println( crntNode.toString() + " is the lowest f_value");
            // look at neighbors, if are not closed, blocked, and exist then add them to the open list with their values.
            Node ret = createNeighbor(currentKnownGrid, crntNode, agent_x, agent_y, openList, closedList); 
            if(ret != null) {
                System.out.println("agent has been found from target and a path is known.");
                for(Node crnt = ret; crnt != null; crnt= crnt.prev) {
                    System.out.print(crnt.toString() + " <- "); 
                }
                System.out.println(" The Path \n");

                printGridWithPath(currentKnownGrid, ret.prev, s_x, s_y);

                //System.out.println("Remainding open list: " + openList);
                //return prev so that it does not contain the agent
                return ret.prev; 
            }
        }

        // if loop exits without returning, then no path is possible
        return null; 
    }

    public static Node createNeighbor(int[][] currentKnownGrid, Node crntNode, int agent_x, int agent_y, PriorityQueue<Node> openList, ArrayList<Node> closedList) {

        // System.out.println("\n" + closedList + " The closed list\n" );
        
        if(isValidIndex(currentKnownGrid, crntNode.x + 1, crntNode.y)) {
            
            Node newNode = new Node(crntNode.x + 1, crntNode.y, crntNode.g_value+1, Math.abs( crntNode.x+1 - agent_x ) + Math.abs( crntNode.y - agent_y ), crntNode); 

            if(newNode.x == agent_x && newNode.y == agent_y) {
                return newNode; 
            }

            if(!closedList.contains(newNode) && !openList.contains(newNode)) {
                openList.add(newNode); 
                //System.out.println("South ADDED, (" + newNode.x + "," + newNode.y + ")");
            }
        }
        
        if(isValidIndex(currentKnownGrid, crntNode.x - 1, crntNode.y)) {
            Node newNode = new Node(crntNode.x - 1, crntNode.y, crntNode.g_value+1, Math.abs( (crntNode.x-1) - agent_x ) +  Math.abs( crntNode.y - agent_y ), crntNode); 

            if(newNode.x == agent_x && newNode.y == agent_y) {
                return newNode; 
            }

            if(!closedList.contains(newNode) && !openList.contains(newNode)) {
                openList.add(newNode); 
                //System.out.println("North ADDED, (" + newNode.x + "," + newNode.y + ")");
            }
        }

        if(isValidIndex(currentKnownGrid, crntNode.x, crntNode.y + 1)) {
            Node newNode = new Node(crntNode.x, crntNode.y+1, crntNode.g_value+1, Math.abs( crntNode.x - agent_x ) + Math.abs( crntNode.y+1 - agent_y ), crntNode); 

            if(newNode.x == agent_x && newNode.y == agent_y) {
                return newNode; 
            }

            if(!closedList.contains(newNode)  && !openList.contains(newNode)) {
                openList.add(newNode); 
                //System.out.println("East ADDED, (" + newNode.x + "," + newNode.y + ")");
            }
        }

        if(isValidIndex(currentKnownGrid, crntNode.x, crntNode.y - 1)) {
            Node newNode = new Node(crntNode.x, crntNode.y-1, crntNode.g_value+1, Math.abs( crntNode.x - agent_x ) +  Math.abs( crntNode.y-1 - agent_y ), crntNode); 

            if(newNode.x == agent_x && newNode.y == agent_y) {
                return newNode; 
            }

            if(!closedList.contains(newNode)  && !openList.contains(newNode)) {
                openList.add(newNode); 
                //System.out.println("West ADDED, (" + newNode.x + "," + newNode.y + ")");
            }
        }
        
        return null; 

    }

    public static boolean isValidIndex(int[][] currentKnownGrid, int x, int y) {

        if(x < 0 || x >= currentKnownGrid.length || y < 0 || y >= currentKnownGrid[0].length || currentKnownGrid[x][y] == 1) {
            //System.out.println("Invalid index: (" + x + "," + y + ")" );
            return false; 
        }

        return true; 
    }

    public static void generateGrid(int[][] knownGrid, int[][] currentKnownGrid, int n, int s_x, int s_y) {

        // knownGrid = new int[n][n];
        // currentKnownGrid = new int[n][n]; 
        for(int i = 0; i < n; i++) {

            for(int j = 0; j < n; j++) {

                Random random = new Random(); 
                int randomNumber = random.nextInt(10); 
                //randomNumber will be 0-9, therefore 30% change for it to be in this range. 
                if(randomNumber <= 2) {
                    knownGrid[i][j] = 1;
                }
            }

        }

        //always assign the agent at (0,0)
        knownGrid[0][0] = 2; 
        currentKnownGrid[0][0] = 2;
        //assign the target
        knownGrid[s_x][s_y] = 3;
        currentKnownGrid[s_x][s_y] = 3;

    }

    public static void printGrid(int[][] grid) {
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                System.out.print(grid[i][j] + " ");
            }
            System.out.println("");
        }
        System.out.println("");
    }

    //print the current known grid with the path, the x and y values can either be the position of the agent or of the target. 
    public static void printGridWithPath(int[][] grid, Node path, int ignore_x, int ignore_y) {

        ArrayList<Node> nodes = new ArrayList<>(); 
        for(Node crnt = path; crnt != null; crnt = crnt.prev) {
            nodes.add(crnt); 
        }

        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {

                if(nodes.contains( new Node(i,j)) && !(i == ignore_x && j == ignore_y)) {
                    System.out.print("\u001B[32mx \u001B[0m");  
                }
                else{
                    System.out.print(grid[i][j] + " ");    
                }
            }
            System.out.println("");
        }
        System.out.println("");
    }

}