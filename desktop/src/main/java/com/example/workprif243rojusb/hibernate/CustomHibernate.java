package com.example.workprif243rojusb.hibernate;

import com.example.workprif243rojusb.model.*;
import com.example.workprif243rojusb.utils.PasswordUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

public class CustomHibernate extends GenericHibernate {
    public CustomHibernate(EntityManagerFactory entityManagerFactory) {
        super(entityManagerFactory);
    }

    public List<User> getAllUsers() {
        return getAll(User.class);
    }

    // Client.petList ir myReservations yra LAZY - uždarius EntityManager jų skaityti nebegalima.
    // Todėl kliento augintinius/rezervacijas gaunam atskira užklausa.
    public List<Pet> getPetsByOwner(Client owner) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Pet> query = cb.createQuery(Pet.class);
            Root<Pet> root = query.from(Pet.class);
            query.select(root).where(cb.equal(root.get("owner").get("id"), owner.getId()));
            return em.createQuery(query).getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    public List<Reservation> getReservationsByClient(Client client) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Reservation> query = cb.createQuery(Reservation.class);
            Root<Reservation> root = query.from(Reservation.class);
            query.select(root).where(cb.equal(root.get("client").get("id"), client.getId()));
            return em.createQuery(query).getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    public List<Reservation> getReservationsByPet(Pet pet) {
        return findWhere(Reservation.class, (cb, root) ->
                List.of(cb.equal(root.get("pet").get("id"), pet.getId())));
    }

    public List<Reservation> getReservationsByService(Service service) {
        return findWhere(Reservation.class, (cb, root) ->
                List.of(cb.equal(root.get("service").get("id"), service.getId())));
    }

    public List<Reservation> getFilteredReservations(Client client, ReservationStatus status) {
        return findWhere(Reservation.class, (cb, root) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (client != null) predicates.add(cb.equal(root.get("client").get("id"), client.getId()));
            if (status != null) predicates.add(cb.equal(root.get("status"), status));
            return predicates;
        });
    }

    public List<Comment> getCommentsByProvider(User provider) {
        return findWhere(Comment.class, (cb, root) ->
                List.of(cb.equal(root.get("provider").get("id"), provider.getId())));
    }

    public List<WorkSchedule> getSchedulesByProvider(User provider) {
        return findWhere(WorkSchedule.class, (cb, root) ->
                List.of(cb.equal(root.get("provider").get("id"), provider.getId())));
    }

    public List<TimeOff> getTimeOffsByProvider(User provider) {
        return findWhere(TimeOff.class, (cb, root) ->
                List.of(cb.equal(root.get("provider").get("id"), provider.getId())));
    }

    public List<Reservation> getReservationsOfProvider(User provider) {
        if (provider instanceof Employee) {
            return findWhere(Reservation.class, (cb, root) ->
                    List.of(cb.equal(root.get("caregiver").get("id"), provider.getId())));
        }
        if (provider instanceof Company) {
            return findWhere(Reservation.class, (cb, root) ->
                    List.of(cb.equal(root.get("service").get("company").get("id"), provider.getId())));
        }
        return new ArrayList<>();
    }

    public List<Message> getPlainMessages() {
        return findWhere(Message.class, (cb, root) ->
                List.of(cb.equal(root.type(), Message.class)));
    }

    private <T> List<T> findWhere(Class<T> entityClass, BiFunction<CriteriaBuilder, Root<T>, List<Predicate>> conditions) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<T> query = cb.createQuery(entityClass);
            Root<T> root = query.from(entityClass);
            query.select(root).where(conditions.apply(cb, root).toArray(new Predicate[0]));
            return em.createQuery(query).getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }

    // DB saugomas tik BCrypt hash, todėl ieškom pagal vardą, o slaptažodį tikrinam BCrypt.checkpw
    public User getUserByCredentials(String login, String psw) {
        User user = getUserByUsername(login);
        if (user == null || !PasswordUtils.matches(psw, user.getPassword())) {
            return null;
        }
        if (!PasswordUtils.isHashed(user.getPassword())) {
            // senas neužšifruotas slaptažodis - perrašom hash'u
            user.setPassword(PasswordUtils.hash(psw));
            update(user);
        }
        return user;
    }

    public User getUserByUsername(String login) {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<User> query = cb.createQuery(User.class);
            Root<User> root = query.from(User.class);
            query.select(root).where(cb.equal(root.get("username"), login));
            return em.createQuery(query).getSingleResult();
        } catch (NoResultException e) {
            return null; // tokio vartotojo nėra - tai ne klaida
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            em.close();
        }
    }
}
