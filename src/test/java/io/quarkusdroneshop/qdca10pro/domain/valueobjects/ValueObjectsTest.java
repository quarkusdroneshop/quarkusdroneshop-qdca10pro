package io.quarkusdroneshop.qdca10pro.domain.valueobjects;

import io.quarkusdroneshop.qdca10pro.domain.EightySixEvent;
import io.quarkusdroneshop.qdca10pro.domain.Item;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 値オブジェクトの純粋ユニットテスト (Quarkus コンテナ不要)。
 */
public class ValueObjectsTest {

    private static final Item ITEM = Item.values()[0];
    private static final Item OTHER = Item.values()[1];

    @Test
    void componentStockObjectsKeepTheirValues() {
        ComponentStockUpdate up = new ComponentStockUpdate(ITEM, 5L);
        assertEquals(ITEM, up.getItem());
        assertEquals(5L, up.getQuantity());
        assertTrue(up.toString().contains("quantity=5"));

        ComponentStockDecrement down = new ComponentStockDecrement(ITEM, 3L);
        assertEquals(ITEM, down.getItem());
        assertEquals(3L, down.getQuantity());
        assertTrue(down.toString().contains("item=" + ITEM));
    }

    @Test
    void eightySixMessageKeepsItsValues() {
        EightySixMessage m = new EightySixMessage("o1", "l1", ITEM);
        assertEquals("o1", m.getOrderId());
        assertEquals("l1", m.getLineItemId());
        assertEquals(ITEM, m.getItem());
        assertTrue(m.toString().contains("orderId='o1'"));
    }

    @Test
    void orderInEqualityAndAccessors() {
        OrderIn a = new OrderIn("o1", "l1", ITEM, "taro");
        assertEquals("o1", a.getOrderId());
        assertEquals("l1", a.getLineItemId());
        assertEquals(ITEM, a.getItem());
        assertEquals("taro", a.getName());
        assertNotNull(a.getTimestamp());
        assertTrue(a.toString().contains("name='taro'"));

        assertEquals(a, a);
        assertNotEquals(a, null);
        assertNotEquals(a, "x");
        assertNotEquals(a, new OrderIn("o2", "l1", ITEM, "taro"));
        assertNotEquals(a, new OrderIn("o1", "l2", ITEM, "taro"));
        assertNotEquals(a, new OrderIn("o1", "l1", OTHER, "taro"));
        assertNotEquals(a, new OrderIn("o1", "l1", ITEM, "jiro"));
        assertEquals(a.hashCode(), a.hashCode());
        // 同じ値でも、作った時刻 (timestamp) が違えば別のもの
        OrderIn b = new OrderIn("o1", "l1", ITEM, "taro");
        assertEquals(a.getTimestamp().equals(b.getTimestamp()), a.equals(b));
    }

    @Test
    void orderUpEqualityAndAccessors() {
        OrderUp a = new OrderUp("o1", "l1", ITEM, "taro", "qdca10pro");
        assertEquals("o1", a.getOrderId());
        assertEquals("l1", a.getLineItemId());
        assertEquals(ITEM, a.getItem());
        assertEquals("taro", a.getName());
        assertEquals("qdca10pro", a.getMadeBy());
        assertNotNull(a.getTimestamp());
        assertTrue(a.toString().contains("madeBy='qdca10pro'"));

        assertEquals(a, a);
        assertNotEquals(a, null);
        assertNotEquals(a, "x");
        assertNotEquals(a, new OrderUp("o2", "l1", ITEM, "taro", "qdca10pro"));
        assertNotEquals(a, new OrderUp("o1", "l2", ITEM, "taro", "qdca10pro"));
        assertNotEquals(a, new OrderUp("o1", "l1", OTHER, "taro", "qdca10pro"));
        assertNotEquals(a, new OrderUp("o1", "l1", ITEM, "jiro", "qdca10pro"));
        assertNotEquals(a, new OrderUp("o1", "l1", ITEM, "taro", "other"));
        assertEquals(a.hashCode(), a.hashCode());
    }

    @Test
    void resultHoldsEitherAnOrderUpOrAnEightySixEvent() {
        OrderUp up = new OrderUp("o1", "l1", ITEM, "taro", "qdca10pro");
        Qdca10proResult ok = new Qdca10proResult(up);
        assertFalse(ok.isEightySixed());
        assertSame(up, ok.getOrderUp());
        assertNull(ok.getEightySixEvent());

        EightySixEvent ev = new EightySixEvent(ITEM);
        Qdca10proResult ng = new Qdca10proResult(ev);
        assertTrue(ng.isEightySixed());
        assertSame(ev, ng.getEightySixEvent());

        ng.setEightySixed(false);
        ng.setOrderUp(up);
        ng.setEightySixEvent(null);
        assertFalse(ng.isEightySixed());
        assertSame(up, ng.getOrderUp());
        assertNull(ng.getEightySixEvent());
    }
}
