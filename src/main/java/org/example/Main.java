package org.example;

import org.example.model.Product;
import org.example.util.HibernateUtil;
import org.example.util.TransactionIsolationLevel;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.util.ArrayList;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        try{
            TransactionIsolationLevel isolationLevel = TransactionIsolationLevel.READ_COMMITTED;
            System.out.println("Testing isolation level: READ_UNCOMMITTED");
            testIsolationLevel(isolationLevel);

            System.out.println("Testing isolation level: READ_COMMITTED");
            testIsolationLevel(isolationLevel);

            System.out.println("Testing isolation level: REPEATABLE_READ");
            testIsolationLevel(isolationLevel);

            System.out.println("Testing isolation level: SERIALIZABLE");
            testIsolationLevel(isolationLevel);


        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            HibernateUtil.shutdown();
        }
    }


    public static Long addProduct(Product product){
        try(Session session = HibernateUtil.getSessionFactory().openSession()){
            Transaction transaction = session.beginTransaction();
            Long productId = (Long) session.save(product);
            transaction.commit();
            System.out.println("Product created with ID: " + productId);
            return productId;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }


    public static void testIsolationLevel(TransactionIsolationLevel isolationLevel){
        try (Session session = HibernateUtil.getSessionFactory().openSession()){
            Transaction transaction = session.beginTransaction();
            session.doWork(connection -> {try {
                connection.setTransactionIsolation(isolationLevel.getLevel());
            } catch (Exception e) {
                e.printStackTrace();
            }});

            Product product = new Product("New Product", new BigDecimal(1000));
            Long productId = addProduct(product);

            System.out.println("Waiting before update...");
            Thread.sleep(5000);

            Product updatedProduct = session.get(Product.class, productId);
            updatedProduct.setName("New Product Name");
            session.update(updatedProduct);

            transaction.commit();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}