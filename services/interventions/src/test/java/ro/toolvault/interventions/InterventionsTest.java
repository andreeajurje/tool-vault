package ro.toolvault.interventions;

import ro.toolvault.testing.ServiceTest;

abstract class InterventionsTest extends ServiceTest {

  InterventionsTest() {
    super("/api/interventions");
  }
}
