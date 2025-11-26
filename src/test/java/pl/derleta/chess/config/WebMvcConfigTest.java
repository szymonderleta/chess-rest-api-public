package pl.derleta.chess.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.web.HateoasPageableHandlerMethodArgumentResolver;
import org.springframework.data.web.HateoasSortHandlerMethodArgumentResolver;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.data.web.PagedResourcesAssemblerArgumentResolver;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WebMvcConfigTest {

    private WebMvcConfig webMvcConfig;
    private List<HandlerMethodArgumentResolver> argumentResolvers;

    @BeforeEach
    void setUp() {
        webMvcConfig = new WebMvcConfig();
        argumentResolvers = new ArrayList<>();
    }

    @Test
    void addArgumentResolvers_shouldAddAllResolvers() {
        // Act
        webMvcConfig.addArgumentResolvers(argumentResolvers);

        // Assert
        assertEquals(3, argumentResolvers.size());
        assertInstanceOf(HateoasPageableHandlerMethodArgumentResolver.class, argumentResolvers.get(0));
        assertInstanceOf(HateoasSortHandlerMethodArgumentResolver.class, argumentResolvers.get(1));
        assertInstanceOf(PagedResourcesAssemblerArgumentResolver.class, argumentResolvers.get(2));
    }

    @Test
    void sortResolver_shouldReturnHateoasSortHandlerMethodArgumentResolver() {
        // Act
        HateoasSortHandlerMethodArgumentResolver resolver = webMvcConfig.sortResolver();

        // Assert
        assertNotNull(resolver);
        assertInstanceOf(HateoasSortHandlerMethodArgumentResolver.class, resolver);
    }

    @Test
    void pageableResolver_shouldReturnHateoasPageableHandlerMethodArgumentResolver() {
        // Act
        HateoasPageableHandlerMethodArgumentResolver resolver = webMvcConfig.pageableResolver();

        // Assert
        assertNotNull(resolver);
        assertInstanceOf(HateoasPageableHandlerMethodArgumentResolver.class, resolver);
    }

    @Test
    void pagedResourcesAssembler_shouldReturnPagedResourcesAssembler() {
        // Act
        PagedResourcesAssembler<?> assembler = webMvcConfig.pagedResourcesAssembler();

        // Assert
        assertNotNull(assembler);
        assertInstanceOf(PagedResourcesAssembler.class, assembler);
    }

    @Test
    void pagedResourcesAssemblerArgumentResolver_shouldReturnPagedResourcesAssemblerArgumentResolver() {
        // Act
        PagedResourcesAssemblerArgumentResolver resolver = webMvcConfig.pagedResourcesAssemblerArgumentResolver();

        // Assert
        assertNotNull(resolver);
        assertInstanceOf(PagedResourcesAssemblerArgumentResolver.class, resolver);
    }

}
