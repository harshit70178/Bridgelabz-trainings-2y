import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class Practice {
    // Follow links, counting each real path once.
    static long size(Path path, Set<Path> seen) throws IOException {
        Path real = path.toRealPath();
        if (!seen.add(real)) return 0;
        if (!Files.isDirectory(real)) return Files.size(real);
        long total = 0;
        try (DirectoryStream<Path> children = Files.newDirectoryStream(real)) {
            for (Path child : children) total += size(child, seen);
        }
        return total;
    }

    record Cell(int row, int col) {}
    static List<List<Cell>> paths(char[][] board, String word, boolean firstOnly) {
        List<List<Cell>> result = new ArrayList<>();
        if (word.isEmpty()) { result.add(List.of()); return result; }
        if (board.length == 0) return result;
        boolean[][] used = new boolean[board.length][board[0].length];
        for (int r=0; r<board.length; r++) {
            for (int c=0; c<board[r].length; c++) {
                visit(board,word,r,c,used,new ArrayList<>(),result,firstOnly);
                if (firstOnly && !result.isEmpty()) return result;
            }
        }
        return result;
    }
    static void visit(char[][] board, String word, int r, int c, boolean[][] used,
                      List<Cell> path,List<List<Cell>> result,boolean firstOnly) {
        if (r<0 || r>=board.length || c<0 || c>=board[r].length || used[r][c]
                || board[r][c]!=word.charAt(path.size())) return;
        used[r][c]=true;
        path.add(new Cell(r,c));
        if (path.size()==word.length()) result.add(List.copyOf(path));
        else {
            for (int dr=-1; dr<=1; dr++) for (int dc=-1; dc<=1; dc++) {
                if ((dr!=0 || dc!=0) && (!firstOnly || result.isEmpty()))
                    visit(board,word,r+dr,c+dc,used,path,result,firstOnly);
            }
        }
        path.remove(path.size()-1);
        used[r][c]=false;
    }

    static class Queens {
        final boolean[][] forbidden;
        final boolean[] col, down, up;
        final int[] placement;
        long states, solutions;
        int[] first;
        Queens(boolean[][] forbidden) {
            this.forbidden=forbidden;
            int n=forbidden.length;
            if(n<1) throw new IllegalArgumentException("Positive board size required");
            placement=new int[n]; col=new boolean[n];
            down=new boolean[2*n-1]; up=new boolean[2*n-1];
        }
        boolean search(int row, boolean firstOnly) {
            states++;
            if (row==placement.length) {
                solutions++;
                if (first==null) first=placement.clone();
                return firstOnly;
            }
            for (int c=0; c<placement.length; c++) {
                int d=row-c+placement.length-1, u=row+c;
                if (forbidden[row][c] || col[c] || down[d] || up[u]) continue;
                placement[row]=c;
                col[c]=down[d]=up[u]=true;
                boolean stop=search(row+1,firstOnly);
                col[c]=down[d]=up[u]=false;
                if (stop) return true;
            }
            return false;
        }
    }
    public static void main(String[] args) throws IOException {
        if (args.length>0) System.out.println("Directory bytes: " + size(Path.of(args[0]),new HashSet<>()));
        char[][] grid={"CATS".toCharArray(),"OREA".toCharArray(),"DEAM".toCharArray(),"ELLS".toCharArray()};
        System.out.println("DREAM paths (zero-based): " + paths(grid,"DREAM",false));
        for (int n : new int[]{4,8}) {
            Queens q=new Queens(new boolean[n][n]); q.search(0,false);
            System.out.printf("%d queens: first %s, %d solutions, %d states%n",n,Arrays.toString(q.first),q.solutions,q.states);
        }
    }
}
