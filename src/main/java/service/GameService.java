package service;

import dao.GameDao;
import model.Game;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * SERVICE - logika bisnis Game.
 * @Service -> didaftarkan sebagai bean Spring, GameDao di-inject otomatis.
 */
@Service
public class GameService {

    private final GameDao gameDao;

    public GameService(GameDao gameDao) {
        this.gameDao = gameDao;
        seedIfEmpty();
    }

    public List<Game> getAllGames() {
        return gameDao.findAll();
    }

    public Game getGame(int id) {
        return gameDao.findById(id);
    }

    /** Fitur baru: pencarian judul + filter genre. */
    public List<Game> searchGames(String keyword, String genre) {
        return gameDao.search(keyword, genre);
    }

    /** Daftar genre unik untuk dropdown filter. */
    public List<String> getAllGenres() {
        return gameDao.findAll().stream()
                .map(Game::getGenre)
                .filter(g -> g != null && !g.isBlank())
                .distinct()
                .sorted()
                .toList();
    }

    public void addGame(Game game) {
        validate(game);
        gameDao.insert(game);
    }

    public void updateGame(Game game) {
        validate(game);
        gameDao.update(game);
    }

    public void deleteGame(int id) {
        gameDao.delete(id);
    }

    /** Isi data contoh saat database masih kosong (sekali saja). */
    public void seedIfEmpty() {
        if (gameDao.count() > 0) return;
        addGame(new Game("1091500", "Cyberpunk 2077", "RPG"));
        addGame(new Game("1245620", "ELDEN RING", "RPG"));
        addGame(new Game("2358720", "Black Myth: Wukong", "Action"));
        addGame(new Game("2215430", "Ghost of Tsushima", "Action"));
        addGame(new Game("1086940", "Baldur's Gate 3", "RPG"));
        addGame(new Game("1174180", "Red Dead Redemption 2", "Adventure"));
    }

    private void validate(Game game) {
        if (game.getAppId() == null || game.getAppId().isBlank()) {
            throw new IllegalArgumentException("Steam AppID wajib diisi.");
        }
        if (game.getTitle() == null || game.getTitle().isBlank()) {
            throw new IllegalArgumentException("Judul game wajib diisi.");
        }
    }
}
