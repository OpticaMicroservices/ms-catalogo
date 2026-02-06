package pe.edu.cibertec.catalogo.service;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.catalogo.dto.*;
import pe.edu.cibertec.catalogo.model.Categoria;
import pe.edu.cibertec.catalogo.model.ImagenProducto;
import pe.edu.cibertec.catalogo.model.Marca;
import pe.edu.cibertec.catalogo.model.Producto;
import pe.edu.cibertec.catalogo.repository.CategoriaRepository;
import pe.edu.cibertec.catalogo.repository.ImagenProductoRepository;
import pe.edu.cibertec.catalogo.repository.MarcaRepository;
import pe.edu.cibertec.catalogo.repository.ProductoRepository;
import pe.edu.cibertec.catalogo.exception.BusinessException;
import pe.edu.cibertec.catalogo.exception.ResourceNotFoundException;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Transactional
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final MarcaRepository marcaRepository;
    private final CategoriaRepository categoriaRepository;
    private final ImagenProductoRepository imagenProductoRepository;
    private final ModelMapper modelMapper;

    @Transactional(readOnly = true)
    public List<ProductoDTO> obtenerTodos() {
        return productoRepository.findAll().stream()
                .map(this::convertirAProductoDTO)
                .collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public Page<ProductoDTO> obtenerTodosPaginado(int page, int size, String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
        return productoRepository.findAll(pageable)
                .map(this::convertirAProductoDTO);
    }

    @Transactional(readOnly = true)
    public List<ProductoSimpleDTO> obtenerActivos() {
        return productoRepository.findByActivo(true).stream()
                .map(this::convertirAProductoSimpleDTO)
                .collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public ProductoDTO obtenerPorId(Integer id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));
        return convertirAProductoDTO(producto);
    }


    @Transactional(readOnly = true)
    public ProductoDTO obtenerPorSku(String sku) {
        Producto producto = productoRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "sku", sku));
        return convertirAProductoDTO(producto);
    }


    @Transactional(readOnly = true)
    public List<ProductoSimpleDTO> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContainingIgnoreCase(nombre).stream()
                .map(this::convertirAProductoSimpleDTO)
                .collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public Page<ProductoDTO> busquedaAvanzada(String searchTerm, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return productoRepository.busquedaAvanzada(searchTerm, pageable)
                .map(this::convertirAProductoDTO);
    }


    @Transactional(readOnly = true)
    public List<ProductoSimpleDTO> filtrarPorMarca(Integer idMarca) {
        return productoRepository.findByMarcaIdMarca(idMarca).stream()
                .map(this::convertirAProductoSimpleDTO)
                .collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public List<ProductoSimpleDTO> filtrarPorCategoria(Integer idCategoria) {
        return productoRepository.findByCategoria_IdCategoria(idCategoria).stream()
                .map(this::convertirAProductoSimpleDTO)
                .collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public List<ProductoSimpleDTO> filtrarPorMarcaYCategoria(Integer idMarca, Integer idCategoria) {
        return productoRepository.findByMarca_IdMarcaAndCategoria_IdCategoria(idMarca, idCategoria).stream()
                .map(this::convertirAProductoSimpleDTO)
                .collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public List<ProductoSimpleDTO> filtrarPorPrecio(BigDecimal precioMin, BigDecimal precioMax) {
        return productoRepository.findByPrecioBetween(precioMin, precioMax).stream()
                .map(this::convertirAProductoSimpleDTO)
                .collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public Page<ProductoDTO> filtrarProductos(
            Integer idMarca,
            Integer idCategoria,
            BigDecimal precioMin,
            BigDecimal precioMax,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return productoRepository.filtrarProductos(idMarca, idCategoria, precioMin, precioMax, pageable)
                .map(this::convertirAProductoDTO);
    }


    @Transactional(readOnly = true)
    public List<ProductoSimpleDTO> obtenerProductosConStock() {
        return productoRepository.findProductosConStock().stream()
                .map(this::convertirAProductoSimpleDTO)
                .collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public Page<ProductoDTO> obtenerProductosPopulares(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return productoRepository.findProductosPopulares(pageable)
                .map(this::convertirAProductoDTO);
    }


    public ProductoDTO crear(ProductoRequestDTO productoRequest) {
        // Validar que no exista un producto con el mismo SKU
        if (productoRequest.getSku() != null &&
                productoRepository.existsBySku(productoRequest.getSku())) {
            throw new BusinessException("Ya existe un producto con el SKU: " + productoRequest.getSku());
        }

        // Obtener marca y categoría
        Marca marca = marcaRepository.findById(productoRequest.getIdMarca())
                .orElseThrow(() -> new ResourceNotFoundException("Marca", "id", productoRequest.getIdMarca()));

        Categoria categoria = categoriaRepository.findById(productoRequest.getIdCategoria())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría", "id", productoRequest.getIdCategoria()));


        // Crear producto
        Producto producto = new Producto();
        producto.setNombre(productoRequest.getNombre());
        producto.setDescripcion(productoRequest.getDescripcion());
        producto.setPrecio(productoRequest.getPrecio());
        producto.setStock(productoRequest.getStock());
        producto.setSku(productoRequest.getSku());
        producto.setMarca(marca);
        producto.setCategoria(categoria);
        producto.setActivo(productoRequest.getActivo() != null ? productoRequest.getActivo() : true);

        Producto productoGuardado = productoRepository.save(producto);
        return convertirAProductoDTO(productoGuardado);
    }


    public ProductoDTO actualizar(Integer id, ProductoRequestDTO productoRequest) {
        Producto productoExistente = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));

        // Validar SKU si cambió
        if (productoRequest.getSku() != null &&
                !productoRequest.getSku().equals(productoExistente.getSku()) &&
                productoRepository.existsBySku(productoRequest.getSku())) {
            throw new BusinessException("Ya existe otro producto con el SKU: " + productoRequest.getSku());
        }

        // Obtener marca y categoría si cambiaron
        if (productoRequest.getIdMarca() != null) {
            Marca marca = marcaRepository.findById(productoRequest.getIdMarca())
                    .orElseThrow(() -> new ResourceNotFoundException("Marca", "id", productoRequest.getIdMarca()));
            productoExistente.setMarca(marca);
        }

        if (productoRequest.getIdCategoria() != null) {
            Categoria categoria = categoriaRepository.findById(productoRequest.getIdCategoria())
                    .orElseThrow(() -> new ResourceNotFoundException("Categoría", "id", productoRequest.getIdCategoria()));
            productoExistente.setCategoria(categoria);
        }

        // Actualizar campos
        productoExistente.setNombre(productoRequest.getNombre());
        productoExistente.setDescripcion(productoRequest.getDescripcion());
        productoExistente.setPrecio(productoRequest.getPrecio());
        productoExistente.setStock(productoRequest.getStock());
        productoExistente.setSku(productoRequest.getSku());

        if (productoRequest.getActivo() != null) {
            productoExistente.setActivo(productoRequest.getActivo());
        }

        Producto productoActualizado = productoRepository.save(productoExistente);
        return convertirAProductoDTO(productoActualizado);
    }


    public void eliminar(Integer id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));

        producto.setActivo(false);
        productoRepository.save(producto);
    }

    public ProductoDTO reactivar(Integer id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));

        producto.setActivo(true);
        Producto productoReactivado = productoRepository.save(producto);
        return convertirAProductoDTO(productoReactivado);
    }


    @Transactional(readOnly = true)
    public boolean verificarStock(Integer idProducto, Integer cantidad) {
        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", idProducto));
        return producto.tieneStock(cantidad);
    }


    public void reducirStock(Integer idProducto, Integer cantidad) {
        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", idProducto));

        if (!producto.tieneStock(cantidad)) {
            throw new BusinessException(
                    String.format("Stock insuficiente para el producto '%s'. Stock disponible: %d, solicitado: %d",
                            producto.getNombre(), producto.getStock(), cantidad)
            );
        }

        producto.reducirStock(cantidad);
        productoRepository.save(producto);
    }


    public void aumentarStock(Integer idProducto, Integer cantidad) {
        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", idProducto));

        producto.aumentarStock(cantidad);
        productoRepository.save(producto);
    }

    public ProductoDTO actualizarStock(Integer idProducto, Integer nuevoStock) {
        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", idProducto));

        if (nuevoStock < 0) {
            throw new BusinessException("El stock no puede ser negativo");
        }

        producto.setStock(nuevoStock);
        Producto productoActualizado = productoRepository.save(producto);
        return convertirAProductoDTO(productoActualizado);
    }


    private ProductoDTO convertirAProductoDTO(Producto producto) {
        ProductoDTO dto = modelMapper.map(producto, ProductoDTO.class);

        // Mapear marca y categoría
        if (producto.getMarca() != null) {
            dto.setMarca(modelMapper.map(producto.getMarca(), MarcaDTO.class));
            dto.setNombreMarca(producto.getMarca().getNombre());
        }

        if (producto.getCategoria() != null) {
            dto.setCategoria(modelMapper.map(producto.getCategoria(), CategoriaDTO.class));
            dto.setNombreCategoria(producto.getCategoria().getNombre());
        }

        // Obtener imágenes
        List<ImagenProducto> imagenes = imagenProductoRepository
                .findByProducto_IdProductoOrderByOrdenAsc(producto.getIdProducto());

        if (!imagenes.isEmpty()) {
            dto.setImagenes(imagenes.stream()
                    .map(img -> modelMapper.map(img, ImagenProductoDTO.class))
                    .collect(Collectors.toList()));

            // Imagen principal
            imagenes.stream()
                    .filter(ImagenProducto::getEsPrincipal)
                    .findFirst()
                    .ifPresent(img -> dto.setImagenPrincipal(img.getUrlImagen()));

            // Si no hay imagen principal, usar la primera
            if (dto.getImagenPrincipal() == null) {
                dto.setImagenPrincipal(imagenes.get(0).getUrlImagen());
            }
        }

        // Campo calculado: disponible
        dto.setDisponible(producto.getStock() != null && producto.getStock() > 0);

        return dto;
    }


    private ProductoSimpleDTO convertirAProductoSimpleDTO(Producto producto) {
        ProductoSimpleDTO dto = modelMapper.map(producto, ProductoSimpleDTO.class);

        // Nombres simples
        if (producto.getMarca() != null) {
            dto.setNombreMarca(producto.getMarca().getNombre());
        }

        if (producto.getCategoria() != null) {
            dto.setNombreCategoria(producto.getCategoria().getNombre());
        }

        // Imagen principal
        imagenProductoRepository.findByProducto_IdProductoAndEsPrincipalTrue(producto.getIdProducto())
                .ifPresent(img -> dto.setImagenPrincipal(img.getUrlImagen()));

        // Si no hay imagen principal, obtener la primera
        if (dto.getImagenPrincipal() == null) {
            imagenProductoRepository.findFirstByProducto_IdProductoOrderByOrdenAsc(producto.getIdProducto())
                    .ifPresent(img -> dto.setImagenPrincipal(img.getUrlImagen()));
        }

        // Disponible
        dto.setDisponible(producto.getStock() != null && producto.getStock() > 0);

        return dto;
    }
}