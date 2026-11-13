package dao;

import model.Game;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * DAO - implementasi Hibernate untuk tabel game.
 * @Repository -> didaftarkan sebagai bean oleh Spring, SessionFactory di-inject.
 */
@Repository
public class GameDaoImpl implements GameDao {

    private final SessionFactory sessionFactory;

    public GameDaoImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public List<Game> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("from Game order by id", Game.class).list();
        }
    }

    @Override
    public Game findById(int id) {
        try (Session session = sessionFactory.openSession()) {
            return session.find(Game.class, id);
        }
    }

    @Override
    public List<Game> search(String keyword, String genre) {
        try (Session session = sessionFactory.openSession()) {
            boolean hasKeyword = keyword != null && !keyword.isBlank();
            boolean hasGenre = genre != null && !genre.isBlank();

            StringBuilder hql = new StringBuilder("from Game g where 1=1");
            if (hasKeyword) hql.append(" and lower(g.title) like :kw");
            if (hasGenre) hql.append(" and lower(g.genre) = :genre");
            hql.append(" order by g.id");

            var query = session.createQuery(hql.toString(), Game.class);
            if (hasKeyword) query.setParameter("kw", "%" + keyword.trim().toLowerCase() + "%");
            if (hasGenre) query.setParameter("genre", genre.trim().toLowerCase());
            return query.list();
        }
    }

    @Override
    public void insert(Game game) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.persist(game);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    @Override
    public void update(Game game) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            session.merge(game);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    @Override
    public void delete(int id) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();
            Game game = session.find(Game.class, id);
            if (game != null) session.remove(game);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    @Override
    public long count() {
        try (Session session = sessionFactory.openSession()) {
            Long n = session.createQuery("select count(g) from Game g", Long.class).getSingleResult();
            return n == null ? 0 : n;
        }
    }
}
