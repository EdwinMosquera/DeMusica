package com.demusica.tienda.controller;

import com.demusica.tienda.model.Producto;
import com.demusica.tienda.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Controlador REST para la entidad Producto */
@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "*")
public class ProductoController {

}
