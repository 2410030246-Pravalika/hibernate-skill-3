package skill_3.skill_3;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

public class App {

    public static void main(String[] args) {

        SessionFactory factory = new Configuration()
                .configure()
                .addAnnotatedClass(Product.class)
                .buildSessionFactory();

        // ---------------- INSERT DATA ----------------
        Session session = factory.openSession();
        Transaction tx = session.beginTransaction();

        session.persist(new Product("Pen","Stationery",10,50));
        session.persist(new Product("Notebook","Stationery",50,30));
        session.persist(new Product("Mouse","Electronics",500,10));
        session.persist(new Product("Keyboard","Electronics",700,5));
        session.persist(new Product("Bag","Accessories",1200,15));
        session.persist(new Product("Bottle","Accessories",300,0));

        tx.commit();
        session.close();

        // ---------------- HQL OPERATIONS ----------------
        Session session2 = factory.openSession();
        session2.beginTransaction();

        // 1.Sort by price ASC
        List<Product> ascList = session2
                .createQuery("FROM Product ORDER BY price ASC", Product.class)
                .list();
        System.out.println("\nPrice Ascending:");
        ascList.forEach(p -> System.out.println(p.getName()+" "+p.getPrice()));

        // 2.Sort by price DESC
        List<Product> descList = session2
                .createQuery("FROM Product ORDER BY price DESC", Product.class)
                .list();
        System.out.println("\nPrice Descending:");
        descList.forEach(p -> System.out.println(p.getName()+" "+p.getPrice()));

        // 3.Sort by quantity DESC
        List<Product> qtyList = session2
                .createQuery("FROM Product ORDER BY quantity DESC", Product.class)
                .list();
        System.out.println("\nQuantity Descending:");
        qtyList.forEach(p -> System.out.println(p.getName()+" "+p.getQuantity()));

        // 4.Pagination - First 3
        Query<Product> page1 = session2.createQuery("FROM Product", Product.class);
        page1.setFirstResult(0);
        page1.setMaxResults(3);

        System.out.println("\nFirst 3 Products:");
        page1.list().forEach(p -> System.out.println(p.getName()));

        // 5. Pagination - Next 3
        Query<Product> page2 = session2.createQuery("FROM Product", Product.class);
        page2.setFirstResult(3);
        page2.setMaxResults(3);

        System.out.println("\nNext 3 Products:");
        page2.list().forEach(p -> System.out.println(p.getName()));

        // 6. Aggregate - Total Count
        Long totalCount = session2
                .createQuery("SELECT COUNT(*) FROM Product", Long.class)
                .uniqueResult();
        System.out.println("\nTotal Products: " + totalCount);

        // 7.Count where quantity > 0
        Long availableCount = session2
                .createQuery("SELECT COUNT(*) FROM Product WHERE quantity > 0", Long.class)
                .uniqueResult();
        System.out.println("Products with quantity > 0: " + availableCount);

        // 8.GROUP BY description
        List<Object[]> groupList = session2
                .createQuery("SELECT description, COUNT(*) FROM Product GROUP BY description", Object[].class)
                .list();

        System.out.println("\nProducts Grouped by Description:");
        for(Object[] row : groupList){
            System.out.println(row[0] + " : " + row[1]);
        }

        // 9. Min & Max price
        Object[] minMax = session2
                .createQuery("SELECT MIN(price), MAX(price) FROM Product", Object[].class)
                .uniqueResult();

        System.out.println("\nMin Price: " + minMax[0]);
        System.out.println("Max Price: " + minMax[1]);

        // 10.Price Range Filter
        List<Product> rangeList = session2
                .createQuery("FROM Product WHERE price BETWEEN 100 AND 800", Product.class)
                .list();

        System.out.println("\nProducts between 100 and 800:");
        rangeList.forEach(p -> System.out.println(p.getName()));

        // 11.LIKE - Starting with 'P'
        List<Product> startList = session2
                .createQuery("FROM Product WHERE name LIKE 'P%'", Product.class)
                .list();

        System.out.println("\nNames starting with 'P':");
        startList.forEach(p -> System.out.println(p.getName()));

        // 12.LIKE - Ending with 'e'
        List<Product> endList = session2
                .createQuery("FROM Product WHERE name LIKE '%e'", Product.class)
                .list();

        System.out.println("\nNames ending with 'e':");
        endList.forEach(p -> System.out.println(p.getName()));

    //13.️⃣LIKE - Containing 'o'
        List<Product> containList = session2
                .createQuery("FROM Product WHERE name LIKE '%o%'", Product.class)
                .list();

        System.out.println("\nNames containing 'o':");
        containList.forEach(p -> System.out.println(p.getName()));

        // 14.Exact length = 4
        List<Product> lengthList = session2
                .createQuery("FROM Product WHERE LENGTH(name) = 4", Product.class)
                .list();

        System.out.println("\nNames with exactly 4 characters:");
        lengthList.forEach(p -> System.out.println(p.getName()));

        session2.getTransaction().commit();
        session2.close();
        factory.close();
    }
}

