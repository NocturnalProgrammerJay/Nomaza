package UnitTesting.TestingDataTypes;

import DataTypes.*;
import Model.*;
import ReadWrite.Json.JSONArray;
import ReadWrite.JsonHandler;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.*;

import static org.junit.jupiter.api.Assertions.*;

/** The whole store, using a saved copy with two sellers. */
class StoreTest {
    @TempDir
    static Path folder;
    static NozamaSystem store;

    @BeforeAll
    static void open() throws Exception {
        Files.writeString(folder.resolve("users.json"), "[{\"000\":{\"username\":\"ann\",\"password\":\"pw\",\"accountType\":\"customer\"}},{\"001\":{\"username\":\"s1\",\"password\":\"pw\",\"accountType\":\"seller\"}}]");
        Files.writeString(folder.resolve("profits.json"), "[{\"s1\":{\"profit\":\"0\",\"revenues\":\"0\",\"costs\":\"0\"}},{\"s2\":{\"profit\":\"0\",\"revenues\":\"0\",\"costs\":\"0\"}}]");
        Files.writeString(folder.resolve("items.json"), "[" + item("000", "10", "15", "s1") + "," + item("001", "20", "40", "s2") + ",{\"b002\":{\"bundleName\":\"Set\",\"vendor\":\"s1\",\"quantity\":\"1\",\"items\":[" + item("000", "10", "15", "s1").replace("\"5\"", "\"2\"") + "]}}]");
        System.setProperty("nozama.data", folder + "/");
        store = NozamaSystem.getInstance();
    }

    static String item(String id, String cost, String price, String seller) {
        return "{\"" + id + "\":{\"name\":\"Thing\",\"invoice_price\":\"" + cost + "\",\"sell_price\":\"" + price + "\",\"description\":\"red, [big] \\\"one\\\"\",\"quantity\":\"5\",\"vendor\":\"" + seller + "\"}}";
    }

    @Test
    void anOrderPaysEachSellerTheirOwnShareAfterCoupons() {
        assertNull(store.logIn("ann", "wrong"));
        assertInstanceOf(CustomerAccount.class, store.logIn("ann", "pw").getAccount());
        assertSame(store.getSeller("s1"), store.logIn("s1", "pw").getAccount());

        IItem first = store.getInventory().get(0), second = store.getInventory().get(1), bundle = store.getInventory().get(2);
        Cart cart = store.getCart();
        assertEquals(5, cart.setQuantity(first, 99));
        assertEquals(2, cart.setQuantity(first, 2));
        cart.setQuantity(second, 1);
        cart.setQuantity(bundle, 1);
        cart.fiveOff = cart.tenOff = true;
        assertEquals(85.5f, cart.getDiscountedTotal());

        store.checkout();
        SellerAccount s1 = store.getSeller("s1"), s2 = store.getSeller("s2");
        assertEquals(60 * .855, s1.getRevenues(), .01);
        assertEquals(40, s1.getCosts(), .01);
        assertEquals(40 * .855, s2.getRevenues(), .01);
        assertEquals(20, s2.getCosts(), .01);
        assertEquals(3, first.getQuantity());
        assertFalse(store.getInventory().contains(bundle), "sold out");
        assertEquals(0, cart.count());
        assertFalse(cart.fiveOff);

        cart.setQuantity(first, 1);
        store.removeListing(first);
        assertEquals(0, cart.count());
    }

    @Test
    void savingKeepsCommasAndBracketsInText() throws Exception {
        JsonHandler json = new JsonHandler();
        JSONArray before = json.getJSONArrayFromJson(folder.resolve("items.json").toString());
        String copy = folder.resolve("copy.json").toString();
        json.writeToJson(copy, before);
        assertEquals(before, json.getJSONArrayFromJson(copy));
    }
}
