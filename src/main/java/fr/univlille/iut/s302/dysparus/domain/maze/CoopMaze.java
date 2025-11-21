package fr.univlille.iut.s302.dysparus.domain.maze;

import fr.univlille.iut.s302.dysparus.domain.Cell;
import fr.univlille.iut.s302.dysparus.domain.Difficulty;

import java.util.*;

/**
 * Représente un labyrinthe pour le mode coopératif.
 * Ce type de labyrinthe est conçu pour forcer la collaboration entre deux joueurs.
 * Il est généré à partir d'un labyrinthe parfait, puis modifié pour inclure
 * une porte verrouillée sur le chemin de chaque joueur. Chaque porte ne peut être
 * ouverte qu'en activant un levier situé sur le chemin de l'autre joueur.
 */
public class CoopMaze extends AbstractMaze {
    public CoopMaze(int a, int b, Difficulty difficulty, String view) {
        super(a, b, difficulty, view, true);
    }

    public CoopMaze(int a, int b, Difficulty difficulty, String view, boolean generate) {
        super(a, b, difficulty, view, generate);
    }

    /**
     * Génère la structure du labyrinthe coopératif.
     */
    @Override
    public void generate() {
        generateCoopMaze(this.grid.length, this.grid[0].length);
    }

    /**
     * Algorithme de génération du labyrinthe coopératif.
     * 1. Génère un labyrinthe parfait comme base.
     * 2. Définit deux points de départ distincts et une sortie commune.
     * 3. Trouve les chemins de chaque joueur vers la sortie.
     * 4. Place une porte verrouillée au milieu du chemin de chaque joueur.
     * 5. Place un levier sur le chemin d'un joueur, qui contrôle la porte de l'autre joueur.
     * @param width La largeur du labyrinthe.
     * @param height La hauteur du labyrinthe.
     */
    private void generateCoopMaze(int width, int height) {
        if (width < 7) width = 7;
        if (height < 7) height = 7;
        
        PerfectMaze perfectMaze = new PerfectMaze(width, height, this.difficulty, this.view);
        this.grid = perfectMaze.getGrid();
        this.marked = new boolean[height][width];
        
        this.clearEnd();
        int sr1 = 1, sc1 = 1;
        int sr2 = 1, sc2 = width - 2;
        this.grid[sr1][sc1] = Cell.Start;
        this.start = new int[]{sr1, sc1};
        this.grid[sr2][sc2] = Cell.Start2;
        this.start2ndPlayer = new int[]{sr2, sc2};
        int er = height - 2;
        int ec = width / 2;
        if (this.grid[er][ec] == Cell.Wall) {
            for (int i = height - 2; i >= 1; i--) {
                if (this.grid[i][ec] != Cell.Wall) {
                    er = i;
                    break;
                }
            }
        }
        this.grid[er][ec] = Cell.End;
        this.end = new int[]{er, ec};
        List<int[]> path1 = findPathForCoop(this.start, this.end);
        List<int[]> path2 = findPathForCoop(this.start2ndPlayer, this.end);
        if (path1.size() > 4 && path2.size() > 4) {
            int idxDoor1 = path1.size() / 2;
            int idxDoor2 = path2.size() / 2;
            int[] d1 = path1.get(idxDoor1);
            int[] d2 = path2.get(idxDoor2);
            this.grid[d1[0]][d1[1]] = Cell.LockedDoor;
            String k1 = posKey(d1[0], d1[1]);
            this.doorLocked.put(k1, true);
            this.leverDoorColors.put(k1, 0);
            this.grid[d2[0]][d2[1]] = Cell.LockedDoor;
            String k2 = posKey(d2[0], d2[1]);
            this.doorLocked.put(k2, true);
            this.leverDoorColors.put(k2, 1);
            int idxLever1 = Math.max(1, Math.min(path2.size() - 2, path2.size() / 3));
            int[] lv1 = path2.get(idxLever1);
            this.grid[lv1[0]][lv1[1]] = Cell.Lever;
            String lk1 = posKey(lv1[0], lv1[1]);
            this.leverDoorColors.put(lk1, 0);
            this.leverToDoor.put(lk1, d1);
            int idxLever2 = Math.max(1, Math.min(path1.size() - 2, path1.size() / 3));
            int[] lv2 = path1.get(idxLever2);
            this.grid[lv2[0]][lv2[1]] = Cell.Lever;
            String lk2 = posKey(lv2[0], lv2[1]);
            this.leverDoorColors.put(lk2, 1);
            this.leverToDoor.put(lk2, d2);
        }
        clearMarks();
    }

    /**
     * Sérialise l'état du labyrinthe coopératif, y compris l'état des leviers et des portes.
     * @return Une chaîne de caractères représentant l'état complet du labyrinthe.
     */
    public String saveCoop() {
        StringBuilder sb = new StringBuilder(this.save());
        sb.append(";");

        leverDoorColors.forEach((k, v) -> sb.append(k).append("=").append(v).append("/"));
        sb.append(";");

        leverToDoor.forEach((k, v) -> sb.append(k).append("=").append(v[0]).append(",").append(v[1]).append("/"));
        sb.append(";");

        doorLocked.forEach((k, v) -> sb.append(k).append("=").append(v).append("/"));

        return sb.toString();
    }

    /**
     * Retourne la position de départ du deuxième joueur.
     * @return Un tableau d'entiers contenant les coordonnées [ligne, colonne].
     */
    public int[] getStart2ndPlayer() {
        return this.start2ndPlayer;
    }

    public Integer getCellColor(int row, int col) {
        String key = posKey(row, col);
        return leverDoorColors.getOrDefault(key, null);
    }

    /**
     * Trouve un chemin entre deux points en utilisant un parcours en largeur (BFS).
     * Utilisé pendant la génération pour placer les portes et les leviers.
     * @param s La position de départ.
     * @param e La position d'arrivée.
     * @return Une liste de coordonnées représentant le chemin.
     */
    private List<int[]> findPathForCoop(int[] s, int[] e) {
        int h = grid.length, w = grid[0].length;
        boolean[][] vis = new boolean[h][w];
        int[][] parentR = new int[h][w];
        int[][] parentC = new int[h][w];
        for (int i = 0; i < h; i++) {
            Arrays.fill(parentR[i], -1);
            Arrays.fill(parentC[i], -1);
        }
        Deque<int[]> q = new ArrayDeque<>();
        q.add(new int[]{s[0], s[1]});
        vis[s[0]][s[1]] = true;
        int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            if (cur[0] == e[0] && cur[1] == e[1]) break;
            for (int[] d : D) {
                int nr = cur[0] + d[0], nc = cur[1] + d[1];
                if (nr >= 0 && nr < h && nc >= 0 && nc < w && !vis[nr][nc] && grid[nr][nc] != Cell.Wall && grid[nr][nc] != Cell.LockedDoor) {
                    vis[nr][nc] = true;
                    parentR[nr][nc] = cur[0];
                    parentC[nr][nc] = cur[1];
                    q.add(new int[]{nr, nc});
                }
            }
        }
        List<int[]> path = new ArrayList<>();
        int cr = e[0], cc = e[1];
        if (!vis[cr][cc]) return path;
        while (!(cr == s[0] && cc == s[1])) {
            path.add(0, new int[]{cr, cc});
            int pr = parentR[cr][cc], pc = parentC[cr][cc];
            cr = pr;
            cc = pc;
        }
        path.add(0, new int[]{s[0], s[1]});
        return path;
    }

    public boolean isLever(int row, int col) {
        return grid[row][col] == Cell.Lever;
    }

    /**
     * Active un levier à une position donnée.
     * L'activation du levier déverrouille et ouvre la porte correspondante,
     * la transformant en cellule vide. Le levier est également retiré.
     * @param row La ligne du levier.
     * @param col La colonne du levier.
     */
    public void activateLever(int row, int col) {
        if (grid == null) return;
        if (row < 0 || row >= grid.length || col < 0 || col >= grid[0].length) return;
        if (grid[row][col] != Cell.Lever) return;
        String leverKey = posKey(row, col);
        if (!leverToDoor.containsKey(leverKey)) {
            grid[row][col] = Cell.Empty;
            leverDoorColors.remove(leverKey);
            return;
        }
        int[] doorPos = leverToDoor.get(leverKey);
        if (doorPos == null || doorPos.length < 2) {
            grid[row][col] = Cell.Empty;
            leverToDoor.remove(leverKey);
            leverDoorColors.remove(leverKey);
            return;
        }
        int dr = doorPos[0], dc = doorPos[1];
        if (dr >= 0 && dr < grid.length && dc >= 0 && dc < grid[0].length) {
            String doorKey = posKey(dr, dc);
            doorLocked.put(doorKey, false);
            grid[dr][dc] = Cell.Empty;
            leverDoorColors.remove(doorKey);
            doorLocked.remove(doorKey);
        }
        grid[row][col] = Cell.Empty;
        leverToDoor.remove(leverKey);
        leverDoorColors.remove(leverKey);
    }

    @Override
    public String getType() {
        return "CoopMaze";
    }
}