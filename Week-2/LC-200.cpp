class Solution {
    void bfs(vector<vector<char>>& grid, int startR, int startC) {
        int rows = grid.size();
        int cols = grid[0].size();
        int dirs[4][2] = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

        queue<pair<int, int>> q;
        q.push({startR, startC});
        grid[startR][startC] = '0';

        while (!q.empty()) {
            auto [r, c] = q.front();
            q.pop();

            for (auto& d : dirs) {
                int nr = r + d[0];
                int nc = c + d[1];
                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && grid[nr][nc] == '1') {
                    grid[nr][nc] = '0';
                    q.push({nr, nc});
                }
            }
        }
    }

public:
    int numIslands(vector<vector<char>>& grid) {
        int islands = 0;

        for (int r = 0; r < grid.size(); ++r) {
            for (int c = 0; c < grid[0].size(); ++c) {
                if (grid[r][c] == '1') {
                    ++islands;
                    bfs(grid, r, c);
                }
            }
        }

        return islands;
    }
};

//We use BFS here becoz is uses less memory and avoids call-stacks when the island count is large
