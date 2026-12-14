package com.programacion.distribuida.customers.repo;

import com.programacion.distribuida.customers.db.PurchaseOrder;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
@Transactional
public class OrderRepository implements PanacheRepositoryBase<PurchaseOrder, Long> {

    private static final String WITH_ITEMS = "select distinct o from PurchaseOrder o left join fetch o.items i ";

    public List<PurchaseOrder> findByCustomer(Long customerId) {
        return this.find(WITH_ITEMS + "where o.customer.id = ?1 order by o.id, i.id.idx", customerId).list();
    }

    public Optional<PurchaseOrder> findWithItems(Long id) {
        return this.find(WITH_ITEMS + "where o.id = ?1 order by i.id.idx", id).stream().findFirst();
    }

    public boolean existsByCustomer(Long customerId) {
        return this.count("customer.id = ?1", customerId) > 0;
    }
}
