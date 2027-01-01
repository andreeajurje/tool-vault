package ro.toolvault.catalogue;

import ro.toolvault.testing.ServiceTest;

abstract class CatalogueTest extends ServiceTest {

  CatalogueTest() {
    super("/api/catalogue");
  }
}
