import java.util.ArrayList;
import java.util.List;

/**
 * TerminalUI - A modern, organized terminal interface for the Pathfinder agent.
 * 
 * Features:
 * - Clean boxed layout with distinct sections
 * - Minimap viewport (instead of full 101x101 dumps)
 * - Color-coded elements for easy scanning
 * - Structured event log (instead of scattered printouts)
 * - Screen clearing for "live" updates
 */
public class TerminalUI {
    
    // ANSI Color Codes
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    public static final String DIM = "\u001B[2m";
    
    // Foreground colors
    public static final String BLACK = "\u001B[30m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";
    
    // Background colors
    public static final String BG_BLACK = "\u001B[40m";
    public static final String BG_RED = "\u001B[41m";
    public static final String BG_GREEN = "\u001B[42m";
    public static final String BG_YELLOW = "\u001B[43m";
    public static final String BG_BLUE = "\u001B[44m";
    public static final String BG_MAGENTA = "\u001B[45m";
    public static final String BG_CYAN = "\u001B[46m";
    public static final String BG_WHITE = "\u001B[47m";
    
    // Bright colors
    public static final String BRIGHT_RED = "\u001B[91m";
    public static final String BRIGHT_GREEN = "\u001B[92m";
    public static final String BRIGHT_YELLOW = "\u001B[93m";
    public static final String BRIGHT_BLUE = "\u001B[94m";
    public static final String BRIGHT_CYAN = "\u001B[96m";
    public static final String BRIGHT_WHITE = "\u001B[97m";
    
    // Box drawing characters (ASCII-compatible for maximum compatibility)
    public static final String HORIZONTAL = "─";
    public static final String VERTICAL = "│";
    public static final String TOP_LEFT = "┌";
    public static final String TOP_RIGHT = "┐";
    public static final String BOTTOM_LEFT = "└";
    public static final String BOTTOM_RIGHT = "┘";
    public static final String T_RIGHT = "├";
    public static final String T_LEFT = "┤";
    public static final String T_DOWN = "┬";
    public static final String T_UP = "┴";
    public static final String CROSS = "┼";
    
    // ASCII fallbacks
    public static final String HORIZONTAL_ASCII = "-";
    public static final String VERTICAL_ASCII = "|";
    public static final String CORNER_ASCII = "+";
    
    // Grid symbols (ASCII only)
    public static final String SYM_AGENT = "A";
    public static final String SYM_TARGET = "T";
    public static final String SYM_BLOCKED = "#";
    public static final String SYM_UNKNOWN = ".";
    public static final String SYM_EMPTY = " ";
    public static final String SYM_PATH = "x";
    public static final String SYM_PATH_ACTIVE = "*";
    
    private int termWidth = 80;
    private int minimapSize = 21; // Must be odd for centering
    private List<LogEntry> eventLog;
    private int maxLogEntries = 6;
    private boolean useColors = true;
    private boolean useEmojis = false;
    private boolean useUnicode = false;
    
    // Current box characters (changes based on useUnicode)
    private String h = HORIZONTAL;
    private String v = VERTICAL;
    private String tl = TOP_LEFT;
    private String tr = TOP_RIGHT;
    private String bl = BOTTOM_LEFT;
    private String br = BOTTOM_RIGHT;
    private String tright = T_RIGHT;
    private String tleft = T_LEFT;
    
    public TerminalUI() {
        this.eventLog = new ArrayList<>();
        detectTerminalWidth();
    }
    
    private void detectTerminalWidth() {
        String cols = System.getenv("COLUMNS");
        if (cols != null) {
            try {
                termWidth = Integer.parseInt(cols);
            } catch (NumberFormatException e) {
                termWidth = 80;
            }
        }
    }
    
    // ==================== Screen Management ====================
    
    public void clearScreen() {
        System.out.print("\u001B[2J\u001B[H");
        System.out.flush();
    }
    
    public void moveCursor(int row, int col) {
        System.out.printf("\u001B[%d;%dH", row, col);
    }
    
    public void hideCursor() {
        System.out.print("\u001B[?25l");
    }
    
    public void showCursor() {
        System.out.print("\u001B[?25h");
    }
    
    // ==================== Color Helpers ====================
    
    public String color(String text, String fg) {
        return useColors ? fg + text + RESET : text;
    }
    
    public String color(String text, String fg, String bg) {
        return useColors ? fg + bg + text + RESET : text;
    }
    
    public String bold(String text) {
        return useColors ? BOLD + text + RESET : text;
    }
    
    // ==================== Box Drawing ====================
    
    public void printBoxTop(String title) {
        updateBoxChars();
        int contentWidth = termWidth - 4;
        System.out.print(tl + repeat(h, contentWidth) + tr + "\n");
        if (title != null && !title.isEmpty()) {
            String centered = center(title, contentWidth);
            System.out.println(v + " " + bold(centered) + " " + v);
            System.out.println(tright + repeat(h, contentWidth) + tleft);
        }
    }
    
    public void printBoxLine(String content) {
        int contentWidth = termWidth - 4;
        String padded = padRight(content, contentWidth);
        System.out.println(v + " " + padded + " " + v);
    }
    
    public void printBoxSeparator() {
        int contentWidth = termWidth - 4;
        System.out.println(tright + repeat(h, contentWidth) + tleft);
    }
    
    public void printBoxBottom() {
        int contentWidth = termWidth - 4;
        System.out.println(bl + repeat(h, contentWidth) + br);
    }
    
    private void updateBoxChars() {
        if (useUnicode) {
            h = HORIZONTAL;
            v = VERTICAL;
            tl = TOP_LEFT;
            tr = TOP_RIGHT;
            bl = BOTTOM_LEFT;
            br = BOTTOM_RIGHT;
            tright = T_RIGHT;
            tleft = T_LEFT;
        } else {
            h = HORIZONTAL_ASCII;
            v = VERTICAL_ASCII;
            tl = CORNER_ASCII;
            tr = CORNER_ASCII;
            bl = CORNER_ASCII;
            br = CORNER_ASCII;
            tright = CORNER_ASCII;
            tleft = CORNER_ASCII;
        }
    }
    
    public void printBoxEmpty() {
        printBoxLine("");
    }
    
    // ==================== Section Headers ====================
    
    public void printSection(String icon, String title) {
        String content = color("[" + icon + "] " + bold(title.toUpperCase()), BRIGHT_CYAN);
        printBoxLine(content);
    }
    
    // ==================== Main Display ====================
    
    public void displayMainScreen(String algorithm, int runNumber, int totalRuns,
                                   int agentX, int agentY, int targetX, int targetY,
                                   int steps, int nodesExpanded) {
        clearScreen();
        
        // Header
        String header = String.format("AGENT PATHFINDER │ Run %d/%d │ Algorithm: %s", 
            runNumber, totalRuns, algorithm);
        printBoxTop(header);
        
        // Status bar
        String status = String.format("Position: (%3d,%3d) → Target: (%3d,%3d) │ Steps: %d │ Nodes: %d",
            agentX, agentY, targetX, targetY, steps, nodesExpanded);
        printBoxLine(color(status, BRIGHT_WHITE));
        printBoxSeparator();
    }
    
    // ==================== Minimap Rendering ====================
    
    public void displayMinimap(int[][] knownGrid, int[][] currentKnownGrid, 
                                int agentX, int agentY, int targetX, int targetY,
                                Node path) {
        printSection("MAP", "AGENT VIEW (21x21 viewport centered on agent)");
        printBoxEmpty();
        
        int halfSize = minimapSize / 2;
        int n = knownGrid.length;
        
        // Build viewport
        updateBoxChars();
        StringBuilder[] rows = new StringBuilder[minimapSize];
        for (int i = 0; i < minimapSize; i++) {
            rows[i] = new StringBuilder();
            rows[i].append(v).append("  ");
        }
        
        // Create path lookup set for quick access
        boolean[][] inPath = new boolean[n][n];
        for (Node p = path; p != null; p = p.prev) {
            inPath[p.x][p.y] = true;
        }
        
        for (int dy = -halfSize; dy <= halfSize; dy++) {
            int rowIdx = dy + halfSize;
            for (int dx = -halfSize; dx <= halfSize; dx++) {
                int gx = agentX + dx;
                int gy = agentY + dy;
                
                String symbol;
                String colorCode = "";
                
                if (gx == agentX && gy == agentY) {
                    symbol = useEmojis ? SYM_AGENT : "A";
                    colorCode = BRIGHT_GREEN;
                } else if (gx == targetX && gy == targetY) {
                    symbol = useEmojis ? SYM_TARGET : "T";
                    colorCode = BRIGHT_YELLOW;
                } else if (gx < 0 || gx >= n || gy < 0 || gy >= n) {
                    symbol = " ";
                } else if (inPath[gx][gy]) {
                    symbol = SYM_PATH_ACTIVE;
                    colorCode = CYAN;
                } else if (currentKnownGrid[gx][gy] == 1) {
                    symbol = SYM_BLOCKED;
                    colorCode = RED;
                } else if (currentKnownGrid[gx][gy] == 2) {
                    symbol = SYM_AGENT;
                    colorCode = GREEN;
                } else if (currentKnownGrid[gx][gy] == 3) {
                    symbol = SYM_TARGET;
                    colorCode = YELLOW;
                } else if (currentKnownGrid[gx][gy] == 0) {
                    // Known empty
                    if (knownGrid[gx][gy] == 1) {
                        // Was actually blocked but we discovered it
                        symbol = SYM_BLOCKED;
                        colorCode = RED;
                    } else {
                        symbol = SYM_EMPTY;
                    }
                } else {
                    symbol = SYM_UNKNOWN;
                    colorCode = DIM + WHITE;
                }
                
                if (useColors && !colorCode.isEmpty()) {
                    rows[rowIdx].append(colorCode).append(symbol).append(RESET).append(" ");
                } else {
                    rows[rowIdx].append(symbol).append(" ");
                }
            }
            rows[rowIdx].append(" ").append(v);
        }
        
        // Print rows
        for (StringBuilder row : rows) {
            // Pad to fit box
            String line = row.toString();
            int visibleLen = visibleLength(line);
            int padding = termWidth - visibleLen - 2;
            if (padding > 0) {
                line = line.substring(0, line.length() - 1) + repeat(" ", padding) + VERTICAL;
            }
            System.out.println(line);
        }
        
        // Legend
        printBoxEmpty();
        String legend = color("#", RED) + " Blocked  " +
                       color(".", WHITE) + " Empty  " +
                       color("*", CYAN) + " Path  " +
                       color("A", GREEN) + " Agent  " +
                       color("T", YELLOW) + " Target  " +
                       color(".", DIM + WHITE) + " Unknown";
        printBoxLine(legend);
        printBoxSeparator();
    }
    
    // ==================== Event Logging ====================
    
    public void logEvent(String message) {
        logEvent(message, "info");
    }
    
    public void logEvent(String message, String type) {
        String timestamp = String.format("%02d:%02d:%02d", 
            (int)(System.currentTimeMillis() / 3600000 % 24),
            (int)(System.currentTimeMillis() / 60000 % 60),
            (int)(System.currentTimeMillis() / 1000 % 60));
        
        String prefix;
        String colorCode;
        
        switch (type) {
            case "success":
                prefix = "[OK]";
                colorCode = GREEN;
                break;
            case "warning":
                prefix = "[WARN]";
                colorCode = YELLOW;
                break;
            case "error":
                prefix = "[ERR]";
                colorCode = RED;
                break;
            case "path":
                prefix = "->";
                colorCode = CYAN;
                break;
            case "search":
                prefix = "[FIND]";
                colorCode = MAGENTA;
                break;
            default:
                prefix = "*";
                colorCode = WHITE;
        }
        
        String formatted = color("[" + timestamp + "]", DIM + WHITE) + " " +
                          color(prefix, colorCode) + " " + message;
        
        eventLog.add(new LogEntry(formatted, type));
        
        // Keep only recent entries
        while (eventLog.size() > maxLogEntries) {
            eventLog.remove(0);
        }
    }
    
    public void displayEventLog() {
        printSection("LOG", "EVENT LOG");
        printBoxEmpty();
        
        if (eventLog.isEmpty()) {
            printBoxLine(color(DIM + "No events yet...", DIM + WHITE));
        } else {
            for (LogEntry entry : eventLog) {
                printBoxLine(entry.message);
            }
        }
        
        // Fill remaining log lines
        for (int i = eventLog.size(); i < maxLogEntries; i++) {
            printBoxLine("");
        }
        
        printBoxSeparator();
    }
    
    // ==================== Path Information ====================
    
    public void displayPathInfo(Node path, int pathCost, int nodesExpanded) {
        printSection("STATS", "PATHFINDING STATUS");
        printBoxEmpty();
        
        if (path != null) {
            String info = String.format("Path Cost: %d │ Nodes Expanded: %d │ Estimated F-value: %d",
                pathCost, nodesExpanded, path.f_value);
            printBoxLine(color(info, BRIGHT_WHITE));
            
            // Show first few waypoints
            StringBuilder waypoints = new StringBuilder("Waypoints: ");
            int count = 0;
            for (Node p = path; p != null && count < 5; p = p.prev) {
                if (count > 0) waypoints.append(" ← ");
                waypoints.append(String.format("(%d,%d)", p.x, p.y));
                count++;
            }
            if (count == 5) waypoints.append(" ...");
            printBoxLine(color(waypoints.toString(), DIM + WHITE));
        } else {
            printBoxLine(color("No valid path found.", RED));
        }
        printBoxSeparator();
    }
    
    // ==================== Summary ====================
    
    public void displaySummary(int totalRuns, long elapsedMs, int successfulRuns) {
        printBoxEmpty();
        String summary = String.format("Completed %d runs in %.2f seconds │ Success rate: %d%%",
            totalRuns, elapsedMs / 1000.0, (successfulRuns * 100 / totalRuns));
        printBoxLine(color(summary, BRIGHT_GREEN));
        printBoxBottom();
    }
    
    public void displayCompletion(String reason) {
        printBoxLine("");
        printBoxLine(color("[OK] " + reason, BRIGHT_GREEN));
        printBoxBottom();
    }
    
    // ==================== Utility Methods ====================
    
    private String repeat(String s, int times) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < times; i++) {
            sb.append(s);
        }
        return sb.toString();
    }
    
    private String center(String s, int width) {
        int pad = (width - s.length()) / 2;
        return repeat(" ", pad) + s + repeat(" ", width - s.length() - pad);
    }
    
    private String padRight(String s, int width) {
        int visible = visibleLength(s);
        if (visible >= width) return s;
        return s + repeat(" ", width - visible);
    }
    
    private int visibleLength(String s) {
        // Strip ANSI codes for length calculation
        return s.replaceAll("\\u001B\\[[0-9;]*m", "").length();
    }
    
    // ==================== Inner Classes ====================
    
    private static class LogEntry {
        String message;
        String type;
        
        LogEntry(String message, String type) {
            this.message = message;
            this.type = type;
        }
    }
    
    // ==================== Configuration ====================
    
    public void setUseColors(boolean useColors) {
        this.useColors = useColors;
    }
    
    public void setUseEmojis(boolean useEmojis) {
        this.useEmojis = useEmojis;
    }
    
    public void setMinimapSize(int size) {
        // Ensure odd number for proper centering
        this.minimapSize = size % 2 == 0 ? size + 1 : size;
    }
    
    public void setUseUnicode(boolean useUnicode) {
        this.useUnicode = useUnicode;
    }
}