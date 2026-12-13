import java.util.*;

public class MazeSolver {

    static int shortestPath(int[][] maze, int[] start, int[] goal) {
        int rows = maze.length, cols = maze[0].length;
        boolean[][] seen = new boolean[rows][cols];
        int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};

        Queue<int[]> queue = new LinkedList<>();
        queue.offer(new int[]{start[0], start[1], 0});   // row, col, distance
        seen[start[0]][start[1]] = true;

        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            if (cur[0] == goal[0] && cur[1] == goal[1]) return cur[2];

            for (int[] d : dirs) {
                int nr = cur[0] + d[0], nc = cur[1] + d[1];
                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols
                        && maze[nr][nc] == 0 && !seen[nr][nc]) {
                    seen[nr][nc] = true;
                    queue.offer(new int[]{nr, nc, cur[2] + 1});
                }
            }
        }
        return -1;   // unreachable
    }

    public static void main(String[] args) {
        int[][] maze = {           // 0 = open, 1 = wall
            {0,0,1,0,0}, {1,0,1,0,1}, {0,0,0,0,0}, {0,1,1,1,0}, {0,0,0,1,0}
        };
        int steps = shortestPath(maze, new int[]{0,0}, new int[]{4,4});
        System.out.println("Shortest path length: " + steps + " steps");
    }
}
