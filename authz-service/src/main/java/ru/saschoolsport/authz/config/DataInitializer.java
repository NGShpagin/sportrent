package ru.saschoolsport.authz.config;

import ru.saschoolsport.authz.entity.Role;
import ru.saschoolsport.authz.exception.ServiceUnavailableException;
import ru.saschoolsport.authz.entity.UserPermission;
import ru.saschoolsport.authz.service.PermissionService;
import ru.saschoolsport.authz.service.RoleService;
import ru.saschoolsport.authz.service.UserRoleService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Set;

@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final int ADMIN_ASSIGN_RETRIES = 20;
    private static final long ADMIN_ASSIGN_DELAY_MS = 3_000;

    private final RoleService roleService;
    private final PermissionService permissionService;
    private final UserRoleService userRoleService;

    @Value("${app.admin.email:admin@saschoolsport.ru}")
    private String adminEmail;

    @Override
    public void run(String... args) {
        // 1. Seed base permissions (idempotent)
        UserPermission userRead = permissionService.findOrCreate(
                "user-service.users.read", "user-service.users", "read", "View users");
        UserPermission userCreate = permissionService.findOrCreate(
                "user-service.users.create", "user-service.users", "create", "Create users");
        UserPermission userUpdate = permissionService.findOrCreate(
                "user-service.users.update", "user-service.users", "update", "Update users");
        UserPermission userDelete = permissionService.findOrCreate(
                "user-service.users.delete", "user-service.users", "delete", "Delete users");
        UserPermission rolesManage = permissionService.findOrCreate(
                "authz-service.roles.manage", "authz-service.roles", "manage", "Manage roles");
        UserPermission modelsRead    = permissionService.findOrCreate(
                "catalog-service.models.read", "catalog-service.models", "read", "View catalog models");
        UserPermission modelsCheck = permissionService.findOrCreate(
                "catalog-service.models.check-availability", "catalog-service.models", "check-availability",
                "Check whether a model is available at a pickup point");
        UserPermission modelsCreate = permissionService.findOrCreate(
                "catalog-service.models.create", "catalog-service.models", "create", "Create a catalog model");
        UserPermission modelsUpdate = permissionService.findOrCreate(
                "catalog-service.models.update", "catalog-service.models", "update", "Update a catalog model");
        UserPermission modelsDelete = permissionService.findOrCreate(
                "catalog-service.models.delete", "catalog-service.models", "delete", "Delete a catalog model");
        UserPermission categoriesRead = permissionService.findOrCreate(
                "catalog-service.categories.read", "catalog-service.categories", "read", "View catalog categories");
        UserPermission pickupPointsRead = permissionService.findOrCreate(
                "catalog-service.pickup-points.read", "catalog-service.pickup-points", "read", "View pickup points");
        UserPermission ordersRead = permissionService.findOrCreate(
                "order-service.orders.read", "order-service.orders", "read", "View all orders");
        UserPermission ordersReadOwn = permissionService.findOrCreate(
                "order-service.orders.read-own", "order-service.orders", "read-own", "View an order");
        UserPermission ordersCreate = permissionService.findOrCreate(
                "order-service.orders.create", "order-service.orders", "create", "Create an order");
        UserPermission ordersCancel = permissionService.findOrCreate(
                "order-service.orders.cancel", "order-service.orders", "cancel", "Cancel an order");
        UserPermission ordersIssue = permissionService.findOrCreate(
                "order-service.orders.issue", "order-service.orders", "issue", "Issue a reserved order");
        UserPermission ordersReturn = permissionService.findOrCreate(
                "order-service.orders.return", "order-service.orders", "return", "Return an issued order");
        UserPermission cartRead = permissionService.findOrCreate(
                "cart-service.cart.read", "cart-service.cart", "read", "View own cart");
        UserPermission cartUpdate = permissionService.findOrCreate(
                "cart-service.cart.update", "cart-service.cart", "update", "Update own cart");
        UserPermission cartItemCreate = permissionService.findOrCreate(
                "cart-service.cart-items.create", "cart-service.cart-items", "create", "Add a model to the cart");
        UserPermission cartItemUpdate = permissionService.findOrCreate(
                "cart-service.cart-items.update", "cart-service.cart-items", "update", "Change the quantity of a cart item");
        UserPermission cartItemDelete = permissionService.findOrCreate(
                "cart-service.cart-items.delete", "cart-service.cart-items", "delete", "Remove an item from the cart");
        UserPermission promocodesRead = permissionService.findOrCreate(
                "promocode-service.promocodes.read", "promocode-service.promocodes", "read", "View promocodes");
        UserPermission promocodesCreate = permissionService.findOrCreate(
                "promocode-service.promocodes.create", "promocode-service.promocodes", "create", "Create a promocode");

        // 2. Seed ADMIN role (idempotent)
        Role adminRole = roleService.findOrCreate("ROLE_ADMIN", "Administrator", "Full system access");
        Role workerRole = roleService.findOrCreate("ROLE_WORKER", "Worker", "WORKER system access");
        Role userRole = roleService.findOrCreate("ROLE_USER", "User", "User system access");

        // 3. Ensure admin role has all permissions
        roleService.addRolePermissions(adminRole.getId(), Set.of(
                userRead.getId(),
                userCreate.getId(),
                userUpdate.getId(),
                userDelete.getId(),
                rolesManage.getId(),
                modelsRead.getId(),
                modelsCheck.getId(),
                modelsCreate.getId(),
                modelsUpdate.getId(),
                modelsDelete.getId(),
                categoriesRead.getId(),
                pickupPointsRead.getId(),
                ordersRead.getId(),
                ordersReadOwn.getId(),
                ordersCreate.getId(),
                ordersCancel.getId(),
                ordersIssue.getId(),
                ordersReturn.getId(),
                cartRead.getId(),
                cartUpdate.getId(),
                cartItemCreate.getId(),
                cartItemUpdate.getId(),
                cartItemDelete.getId(),
                promocodesRead.getId(),
                promocodesCreate.getId()
        ));

        roleService.addRolePermissions(workerRole.getId(), Set.of(
                userRead.getId(),
                modelsRead.getId(),
                modelsCheck.getId(),
                categoriesRead.getId(),
                pickupPointsRead.getId(),
                ordersRead.getId(),
                ordersReadOwn.getId(),
                ordersCreate.getId(),
                ordersCancel.getId(),
                ordersIssue.getId(),
                ordersReturn.getId(),
                cartRead.getId(),
                cartUpdate.getId(),
                cartItemCreate.getId(),
                cartItemUpdate.getId(),
                cartItemDelete.getId()
        ));

        roleService.addRolePermissions(userRole.getId(), Set.of(
                userRead.getId(),
                modelsRead.getId(),
                modelsCheck.getId(),
                categoriesRead.getId(),
                pickupPointsRead.getId(),
                ordersCreate.getId(),
                ordersReadOwn.getId(),
                ordersCancel.getId(),
                cartRead.getId(),
                cartUpdate.getId(),
                cartItemCreate.getId(),
                cartItemUpdate.getId(),
                cartItemDelete.getId()
        ));

        // 4. Assign admin role — retry because user-service may still be initializing
        assignAdminRoleWithRetry(adminRole.getId());
    }

    private void assignAdminRoleWithRetry(Long adminRoleId) {
        for (int attempt = 1; attempt <= ADMIN_ASSIGN_RETRIES; attempt++) {
            try {
                userRoleService.assignRoleByEmail(adminEmail, adminRoleId);
                log.info("Admin role assigned to {}", adminEmail);
                return;
            } catch (FeignException.NotFound e) {
                log.info("Attempt {}/{}: admin user not yet available in user-service, retrying in {}ms...",
                        attempt, ADMIN_ASSIGN_RETRIES, ADMIN_ASSIGN_DELAY_MS);
            } catch (FeignException e) {
                log.warn("Attempt {}/{}: user-service unreachable ({}), retrying in {}ms...",
                        attempt, ADMIN_ASSIGN_RETRIES, e.status(), ADMIN_ASSIGN_DELAY_MS);
            } catch (ServiceUnavailableException e) {
                log.info("Attempt {}/{}: user-service not registered/reachable yet, retrying in {}ms...",
                        attempt, ADMIN_ASSIGN_RETRIES, ADMIN_ASSIGN_DELAY_MS);
            } catch (IllegalStateException e) {
                log.warn("Attempt {}/{}: user-service unavailable ({}), retrying in {}ms...",
                        attempt, ADMIN_ASSIGN_RETRIES, e.getMessage(), ADMIN_ASSIGN_DELAY_MS);
            }

            if (attempt < ADMIN_ASSIGN_RETRIES) {
                try {
                    Thread.sleep(ADMIN_ASSIGN_DELAY_MS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    log.warn("Admin role assignment interrupted");
                    return;
                }
            }
        }
        log.warn("Could not assign admin role after {} attempts — will need manual assignment", ADMIN_ASSIGN_RETRIES);
    }
}
