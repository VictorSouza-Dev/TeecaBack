package model.bo.admin;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.CategoryDAO;
import model.dao.DashboardDAO;
import model.dto.response.admin.ResponseAdminDashboardJson;
import model.dto.response.admin.ResponseAdminSalesJson;
import model.entity.enums.OrderStatus;
import model.entity.enums.UserRole;
import model.mapper.AdminMapper;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@RequestScoped
public class AdminDashboardBO {

    private static final int LIST_LIMIT = 5;
    private static final Duration RECENT_SALES = Duration.ofDays(30);
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);

    @Inject DashboardDAO dashboardDAO;
    @Inject CategoryDAO categoryDAO;
    @Inject AdminMapper adminMapper;

    /** Produtos com quantidade menor ou igual a este valor são considerados com estoque baixo. */
    @ConfigProperty(name = "teca.admin.low-stock-threshold", defaultValue = "2")
    int lowStockThreshold;

    @Transactional
    public ResponseAdminDashboardJson getDashboard() {
        return ResponseAdminDashboardJson.builder()
                .totalProducts(dashboardDAO.countProducts())
                .totalStockUnits(dashboardDAO.countStockUnits())
                .totalStockValue(dashboardDAO.stockValue())
                .outOfStockProducts(dashboardDAO.countOutOfStock())
                .lowStockProductCount(dashboardDAO.countLowStock(lowStockThreshold))
                .lowStockThreshold(lowStockThreshold)
                .totalCategories(dashboardDAO.countCategories())
                .totalUsers(dashboardDAO.countUsers())
                .activeUsers(dashboardDAO.countActiveUsers())
                .adminUsers(dashboardDAO.countUsersByRole(UserRole.ADMIN))
                .totalCarts(dashboardDAO.countCarts())
                .cartsWithItems(dashboardDAO.countCartsWithItems())
                .totalCartUnits(dashboardDAO.countCartUnits())
                .totalFavorites(dashboardDAO.countFavorites())
                .recentProducts(dashboardDAO.findRecentProducts(LIST_LIMIT).stream()
                        .map(adminMapper::toProductSummary)
                        .toList())
                .lowStockProducts(dashboardDAO.findLowStock(lowStockThreshold, LIST_LIMIT).stream()
                        .map(adminMapper::toProductSummary)
                        .toList())
                .productsByCategory(categoryDAO.findAllWithProductCount())
                .mostFavorited(dashboardDAO.findMostFavorited(LIST_LIMIT))
                .sales(getSales())
                .build();
    }

    private ResponseAdminSalesJson getSales() {
        var totals = dashboardDAO.orderTotalsByStatus();
        long total = totals.stream().mapToLong(DashboardDAO.StatusTotals::orders).sum();

        var paid = totalsOf(totals, OrderStatus.PAGO);
        var awaiting = totalsOf(totals, OrderStatus.AGUARDANDO_PAGAMENTO);
        var cancelled = totalsOf(totals, OrderStatus.CANCELADO);
        var refunded = totalsOf(totals, OrderStatus.ESTORNADO);

        var averageTicket = paid.orders() == 0
                ? ZERO
                : paid.amount().divide(BigDecimal.valueOf(paid.orders()), 2, RoundingMode.HALF_UP);

        return ResponseAdminSalesJson.builder()
                .totalOrders(total)
                .paidOrders(paid.orders())
                .awaitingOrders(awaiting.orders())
                .cancelledOrders(cancelled.orders())
                .refundedOrders(refunded.orders())
                .revenue(paid.amount())
                .revenueLast30Days(dashboardDAO.revenueSince(Instant.now().minus(RECENT_SALES)))
                .averageTicket(averageTicket)
                .awaitingAmount(awaiting.amount())
                .refundedAmount(refunded.amount())
                .unitsSold(dashboardDAO.countUnitsSold())
                .bestSellers(dashboardDAO.findBestSellers(LIST_LIMIT))
                .byPaymentMethod(dashboardDAO.salesByPaymentMethod())
                .build();
    }

    private static DashboardDAO.StatusTotals totalsOf(
            List<DashboardDAO.StatusTotals> totals, OrderStatus status
    ) {
        return totals.stream()
                .filter(item -> item.status() == status)
                .findFirst()
                .orElse(new DashboardDAO.StatusTotals(status, 0, ZERO));
    }
}
