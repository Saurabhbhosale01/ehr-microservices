package com.helthyfy.keycloak;

import jakarta.ws.rs.NotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.ClientRepresentation;
import org.keycloak.representations.idm.RealmRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.RolesRepresentation;
import org.springframework.stereotype.Service;
import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class RealmService {

    private static final String APP_CLIENT_ID = "healthify-app";
    private static final List<String> ROLES = List.of("PRACTICE_ADMIN","FRONT_DESK", "PROVIDER", "PATIENT");

    private final Keycloak keycloak;    // the bean from KeycloakAdminConfig


    // Creates the realm with its client and roles in ONE call to Keycloak.
    // One call means it fully works or fully fails - no half-built realm.
    public void createRealm (String realmName, String displayName){
        if (realmExists(realmName)) {
            log.info("Realm {} already exists, skipping", realmName);
            return;
        }
        RealmRepresentation  realm = new RealmRepresentation();
        realm.setRealm(realmName);
        realm.setDisplayName(displayName);
        realm.setEnabled(true);    //This means the realm is active.

      /**  "setRegistrationAllowed": This controls whether users can register themselves through Keycloak's registration page.
       "false" means users cannot independently create accounts through that page.
       Your backend can still create users through the Admin API. **/
        realm.setRegistrationAllowed(false);

        realm.setLoginWithEmailAllowed(true);  //This allows users to log in using their email address instead of only their username.
        realm.setDuplicateEmailsAllowed(false);
        realm.setClients(List.of(appClient()));   //In Keycloak, a client represents an application or service that uses Keycloak for authentication.
        realm.setRoles(realmRoles());

        keycloak.realms().create(realm);   //Actually create the realm
        log.info("Realm {} created", realmName);
    }



//    This method checks whether the realm exists.
    private boolean realmExists(String realmName){
        try {
            keycloak.realms().realm(realmName).toRepresentation();
            return true;
        }
        catch (NotFoundException e){
            return false;
        }
    }


//    This method creates the client configuration.
    private ClientRepresentation appClient(){

        ClientRepresentation client = new ClientRepresentation();
        client.setClientId(APP_CLIENT_ID);
        client.setEnabled(true);   //This makes the client active.
        client.setPublicClient(true);
        client.setDirectAccessGrantsEnabled(true);
        client.setStandardFlowEnabled(false);      //This disables the Authorization Code Flow.
        return client;
    }


//    preparing the realm-level roles that you want to create in Keycloak.
    private RolesRepresentation realmRoles() {
        List<RoleRepresentation> roles = ROLES.stream()
                .map(name -> {
                    RoleRepresentation role = new RoleRepresentation();
                    role.setName(name);
                    return role;
                }).toList();
        RolesRepresentation rolesRepresentation = new RolesRepresentation();
        rolesRepresentation.setRealm(roles);
        return rolesRepresentation;
    }
}
