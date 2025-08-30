package com.shubho.ecommerce.service;

import com.shubho.ecommerce.exceptions.APIException;
import com.shubho.ecommerce.exceptions.ResourceNotFoundException;
import com.shubho.ecommerce.model.Cart;
import com.shubho.ecommerce.model.Category;
import com.shubho.ecommerce.model.Product;
import com.shubho.ecommerce.payload.CartDTO;
import com.shubho.ecommerce.payload.ProductDTO;
import com.shubho.ecommerce.payload.ProductResponse;
import com.shubho.ecommerce.repositories.CartRepository;
import com.shubho.ecommerce.repositories.CategoryRepository;
import com.shubho.ecommerce.repositories.ProductRepository;
import com.shubho.ecommerce.util.PagingUtil;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private FileService fileService;

    @Autowired
    private CartService cartService;

    @Value("${project.images}")
    private String imageUploadPath;

    public ProductServiceImpl(CategoryRepository categoryRepository, ProductRepository productRepository, CartRepository cartRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
    }

    @Override
    public ProductDTO addProduct(ProductDTO productDTO, Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));

        boolean isProductNotPresent = true;
        List<Product> products = category.getProducts();
        for (Product product : products) {
            if (product.getProductName().equals(productDTO.getProductName())) {
                isProductNotPresent = false;
                break;
            }
        }

        if (isProductNotPresent) {
            Product product = modelMapper.map(productDTO, Product.class);
            product.setImage("default.png");
            product.setCategory(category);
            double specialPrice = product.getPrice() * (1 - product.getDiscount() * 0.01);
            if (specialPrice < 0) {
                throw new IllegalArgumentException("Special price cannot be negative");
            }
            product.setSpecialPrice(specialPrice);
            Product savedProduct =  this.productRepository.save(product);
            return modelMapper.map(savedProduct, ProductDTO.class);
        } else {
            throw new APIException("Product Already exists in the category");
        }
    }

    @Override
    public ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Pageable pageDetails = PagingUtil.createPageable(pageNumber, pageSize, sortBy, sortOrder);
        Page<Product> productsPage = productRepository.findAll(pageDetails);
        if (productsPage.isEmpty()) {
            throw new APIException("No products available yet !!!");
        }
        return getProductResponse(productsPage);
    }

    @Override
    public ProductResponse searchByCategory(Long categoryId, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Pageable pageDetails = PagingUtil.createPageable(pageNumber, pageSize, sortBy, sortOrder);
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "categoryId", categoryId));
        Page<Product> productsPage = productRepository.findByCategoryOrderByPriceAsc(category, pageDetails);
        return getProductResponse(productsPage);
    }

    @Override
    public ProductResponse searchProductsByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Pageable pageDetails = PagingUtil.createPageable(pageNumber, pageSize, sortBy, sortOrder);
        Page<Product> productsPage = productRepository.findByProductNameLikeIgnoreCase("%" + keyword + "%", pageDetails);
        return getProductResponse(productsPage);
    }

    private ProductResponse getProductResponse(Page<Product> productsPage) {
        List<Product> products = productsPage.getContent();
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(
                products.stream()
                        .map(product -> modelMapper.map(product, ProductDTO.class))
                        .toList()
        );
        productResponse.setPageNumber(productsPage.getNumber());
        productResponse.setPageSize(productsPage.getSize());
        productResponse.setTotalElements(productsPage.getTotalElements());
        productResponse.setTotalPages(productsPage.getTotalPages());
        productResponse.setIsLastPage(productsPage.isLast());
        return productResponse;
    }

    @Override
    public ProductDTO updateProduct(ProductDTO productDTO, Long productId) {
        Product productFromDB = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));
        Product productToUpdate = modelMapper.map(productDTO, Product.class);
        productFromDB.setProductName(productToUpdate.getProductName());
        productFromDB.setDescription(productToUpdate.getDescription());
        productFromDB.setQuantity(productToUpdate.getQuantity());
        productFromDB.setPrice(productToUpdate.getPrice());
        productFromDB.setDiscount(productToUpdate.getDiscount());
        productFromDB.setSpecialPrice(productToUpdate.getSpecialPrice());

        productFromDB = productRepository.save(productFromDB);

        List<Cart> carts = cartRepository.findCartsByProductId(productId);
        List<CartDTO> cartDTOS = carts.stream().map(cart -> {
            CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
            List<ProductDTO> productDTOS = cart.getCartItems().stream()
                    .map(p -> modelMapper.map(p.getProduct(), ProductDTO.class))
                    .toList();
            cartDTO.setProducts(productDTOS);
            return cartDTO;
        }).toList();

        cartDTOS.forEach(cartDTO -> cartService.updateProductInCart(cartDTO.getCartId(), productId));

        return modelMapper.map(productFromDB, ProductDTO.class);
    }

    @Override
    public ProductDTO deleteProduct(Long productId) {
        Product productFromDB = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        List<Cart> carts = cartRepository.findCartsByProductId(productId);
        carts.forEach(cart -> cartService.deleteProductFromCart(cart.getCartId(), productId));

        productRepository.delete(productFromDB);
        return modelMapper.map(productFromDB, ProductDTO.class);
    }

    @Override
    public ProductDTO updateProductImage(Long productId, MultipartFile image) throws IOException {
        Product productFromDB = productRepository.findById(productId)
            .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        String fileName = fileService.uploadImage(imageUploadPath, image);

        productFromDB.setImage(fileName);
        Product updatedProduct = productRepository.save(productFromDB);
        return modelMapper.map(updatedProduct, ProductDTO.class);
    }
}
