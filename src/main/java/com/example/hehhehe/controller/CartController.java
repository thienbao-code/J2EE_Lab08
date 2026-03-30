package com.example.hehhehe.controller;

import com.example.hehhehe.entity.Order;
import com.example.hehhehe.model.CartItem;
import com.example.hehhehe.service.CartService;
import com.example.hehhehe.service.ProductCatalogService;
import com.example.hehhehe.service.ProductCatalogService.ProductPage;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class CartController {
    private final ProductCatalogService productCatalogService;
    private final CartService cartService;

    public CartController(ProductCatalogService productCatalogService, CartService cartService) {
        this.productCatalogService = productCatalogService;
        this.cartService = cartService;
    }

    @GetMapping({"/", "/cart"})
    public String showCart(@RequestParam(defaultValue = "") String keyword,
                           @RequestParam(defaultValue = "") String category,
                           @RequestParam(defaultValue = "") String sort,
                           @RequestParam(defaultValue = "0") int page,
                           Model model,
                           HttpSession session) {
        List<CartItem> cartItems = cartService.getCart(session);
        ProductPage productPage = productCatalogService.getProducts(keyword, category, sort, page, 5);
        model.addAttribute("products", productPage.items());
        model.addAttribute("categories", productCatalogService.getCategories());
        model.addAttribute("currentPage", productPage.currentPage());
        model.addAttribute("totalPages", productPage.totalPages());
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        model.addAttribute("sort", sort);
        model.addAttribute("cartItems", cartItems);
        model.addAttribute("totalAmount", cartService.calculateTotal(cartItems));
        return "cart";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            RedirectAttributes redirectAttributes,
                            HttpSession session) {
        cartService.addToCart(productId, quantity, session);
        redirectAttributes.addFlashAttribute("message", "Da them san pham vao gio hang.");
        return "redirect:/cart";
    }

    @PostMapping("/cart/checkout")
    public String checkout(@RequestParam(required = false) String account, HttpSession session, Model model) {
        Order order = cartService.checkout(session, account);
        model.addAttribute("order", order);
        return "checkout-success";
    }
}
