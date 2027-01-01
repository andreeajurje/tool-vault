package ro.toolvault.interventions.client;

import java.util.UUID;
import ro.toolvault.shared.Language;

record ClientResponse(
    UUID id, String name, String phone, String email, String address, Language documentLanguage) {}
