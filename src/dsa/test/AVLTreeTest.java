package dsa.test;

import dsa.AVLTree;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AVLTreeTest {

    // вставка и поиск по одному ключу
    @Test
    void insertAndFind_singleKey() {
        AVLTree<Integer> tree = new AVLTree<>();
        tree.insert(10, 1);

        List<Integer> ids = tree.find(10);

        assertEquals(1, ids.size());
        assertTrue(ids.contains(1));
    }

    // несколько id для одного ключа (один ключ -> несколько фильмов)
    @Test
    void insertAndFind_multipleIdsForSameKey() {
        AVLTree<Integer> tree = new AVLTree<>();
        tree.insert(10, 1);
        tree.insert(10, 2);
        tree.insert(10, 3);

        List<Integer> ids = tree.find(10);

        assertEquals(3, ids.size());
        assertTrue(ids.contains(1));
        assertTrue(ids.contains(2));
        assertTrue(ids.contains(3));
    }

    // диапазонный поиск по целочисленным ключам (имитация vote_average как int)
    @Test
    void rangeQuery_intKeys_middleInterval() {
        AVLTree<Integer> tree = new AVLTree<>();
        tree.insert(10, 1);
        tree.insert(20, 2);
        tree.insert(30, 3);
        tree.insert(40, 4);

        List<Integer> ids = tree.rangeQuery(15, 35);

        // попадают ключи 20 и 30
        assertEquals(2, ids.size());
        assertTrue(ids.contains(2));
        assertTrue(ids.contains(3));
    }

    // диапазонный поиск по LocalDate (как для release_date)
    @Test
    void rangeQuery_localDateKeys() {
        AVLTree<LocalDate> tree = new AVLTree<>();
        LocalDate d1 = LocalDate.parse("2020-01-01");
        LocalDate d2 = LocalDate.parse("2020-02-01");
        LocalDate d3 = LocalDate.parse("2020-03-01");

        tree.insert(d1, 1);
        tree.insert(d2, 2);
        tree.insert(d3, 3);

        // диапазон только для средней даты
        List<Integer> idsMid = tree.rangeQuery(
                LocalDate.parse("2020-01-15"),
                LocalDate.parse("2020-02-15")
        );

        assertEquals(1, idsMid.size());
        assertTrue(idsMid.contains(2));

        // полный диапазон
        List<Integer> idsAll = tree.rangeQuery(
                LocalDate.parse("2019-12-31"),
                LocalDate.parse("2020-12-31")
        );

        assertEquals(3, idsAll.size());
        assertTrue(idsAll.contains(1));
        assertTrue(idsAll.contains(2));
        assertTrue(idsAll.contains(3));
    }

    // диапазон по double (как для vote_average)
    @Test
    void rangeQuery_doubleKeys() {
        AVLTree<Double> tree = new AVLTree<>();
        tree.insert(5.0, 1);
        tree.insert(6.5, 2);
        tree.insert(7.2, 3);

        List<Integer> ids = tree.rangeQuery(5.5, 7.0);

        assertEquals(1, ids.size());
        assertTrue(ids.contains(2));
    }
}
