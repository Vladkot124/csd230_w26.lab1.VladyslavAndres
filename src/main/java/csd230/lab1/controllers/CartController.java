package csd230.lab1.controllers;

import csd230.lab1.entities.BookEntity;
import csd230.lab1.entities.CartEntity;
import csd230.lab1.entities.OrderEntity;
import csd230.lab1.entities.ProductEntity;
import csd230.lab1.entities.UserEntity;
import csd230.lab1.repositories.BookEntityRepository;
import csd230.lab1.repositories.CartRepository;
import csd230.lab1.repositories.OrderEntityRepository;
import csd230.lab1.repositories.ProductRepository;
import csd230.lab1.repositories.UserEntityRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartRepository cartRepo;
    private final ProductRepository productRepo;
    private final OrderEntityRepository orderRepo;
    private final BookEntityRepository bookRepo;
    private final UserEntityRepository userRepo;

    public CartController(
            CartRepository cartRepo,
            ProductRepository productRepo,
            OrderEntityRepository orderRepo,
            BookEntityRepository bookRepo,
            UserEntityRepository userRepo
    ) {
        this.cartRepo = cartRepo;
        this.productRepo = productRepo;
        this.orderRepo = orderRepo;
        this.bookRepo = bookRepo;
        this.userRepo = userRepo;
    }

    private CartEntity getCartForCurrentUser(Principal principal) {
        String username = principal.getName();
        UserEntity user = userRepo.findByUsername(username);

        CartEntity cart = cartRepo.findByUser(user);

        if (cart == null) {
            cart = new CartEntity();
            cart.setUser(user);
            cart.setCustomerName(username);
            cart.setCreatedAt(LocalDateTime.now());
            cartRepo.save(cart);
        }

        return cart;
    }

    @GetMapping
    public String cartPage(Model model, Principal principal) {
        CartEntity cart = getCartForCurrentUser(principal);

        double total = cart.getProducts().stream()
                .mapToDouble(ProductEntity::getPrice)
                .sum();

        model.addAttribute("cart", cart);
        model.addAttribute("total", total);
        return "cartDetails";
    }

    // (Lab uses GET links for add/remove) :contentReference[oaicite:6]{index=6}
    @GetMapping("/add/{productId}")
    public String addToCart(@PathVariable Long productId, Principal principal) {
        CartEntity cart = getCartForCurrentUser(principal);
        ProductEntity product = productRepo.findById(productId).orElseThrow();

        cart.addProduct(product);
        cartRepo.save(cart);

        return "redirect:/books";
    }

    @GetMapping("/remove/{productId}")
    public String removeFromCart(@PathVariable Long productId, Principal principal) {
        CartEntity cart = getCartForCurrentUser(principal);
        ProductEntity product = productRepo.findById(productId).orElseThrow();

        cart.removeProduct(product);
        cartRepo.save(cart);

        return "redirect:/cart";
    }

    @Transactional
    @PostMapping("/checkout")
    public String checkout(Principal principal) {
        CartEntity cart = getCartForCurrentUser(principal);

        if (cart.getProducts().isEmpty()) {
            return "redirect:/cart";
        }

        OrderEntity order = new OrderEntity();
        order.setOrderDate(LocalDateTime.now());

        double total = 0.0;

        for (ProductEntity p : cart.getProducts()) {
            total += p.getPrice();
            order.getProducts().add(p);

            if (p instanceof BookEntity) {
                BookEntity managedBook = bookRepo.findById(p.getId()).orElseThrow();
                Integer copies = managedBook.getCopies();
                int safeCopies = (copies == null) ? 0 : copies;

                managedBook.setCopies(Math.max(0, safeCopies - 1));
                bookRepo.save(managedBook);
            }
        }

        order.setTotalAmount(total);
        orderRepo.save(order);

        cart.getProducts().clear();
        cartRepo.save(cart);

        return "redirect:/orders/" + order.getId();
    }
}
