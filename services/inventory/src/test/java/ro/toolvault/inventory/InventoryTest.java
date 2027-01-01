package ro.toolvault.inventory;

import ro.toolvault.testing.ServiceTest;

abstract class InventoryTest extends ServiceTest {

  InventoryTest() {
    super("/api/inventory");
  }
}
