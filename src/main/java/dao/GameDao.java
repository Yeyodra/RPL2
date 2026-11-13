package dao;

import model.Game;

import java.util.List;

/**
 * DAO - kontrak (interface) operasi database untuk Game.
 */
public interface GameDao {

    List<Game> findAll();

    Game findById(int id);

    /** Fitur baru: cari berdasarkan judul dan/atau genre. */
    List<Game> search(String keyword, String genre);

    void insert(Game game);

    void update(Game game);

    void delete(int id);

    long count();
}
