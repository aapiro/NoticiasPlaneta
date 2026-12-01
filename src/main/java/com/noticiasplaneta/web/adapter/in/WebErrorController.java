package com.noticiasplaneta.web.adapter.in;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Página de error propia, en español.
 *
 * <p>Sin esto, cualquier URL mal escrita devuelve la "Whitelabel Error Page" de
 * Spring: en inglés, con la marca del framework y detalles del servidor.
 *
 * <p>Y hay un segundo motivo, menos obvio: una respuesta que el navegador no
 * reconoce como HTML se ofrece para descargar en vez de mostrarse. Todo lo que
 * pueda acabar en una barra de direcciones tiene que contestar HTML.
 */
@Controller
class WebErrorController implements ErrorController {

    @RequestMapping("/error")
    String error(HttpServletRequest request, HttpServletResponse response, Model model) {
        int codigo = codigoDe(request);
        var estado = HttpStatus.resolve(codigo);
        if (estado == null) {
            estado = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        // El estado se fija a mano: devolver una vista sin esto contesta 200, y un
        // 200 con "esa página no existe" confunde a los buscadores y a los monitores.
        response.setStatus(codigo);

        model.addAttribute("codigo", codigo);
        model.addAttribute("titulo", switch (estado) {
            case NOT_FOUND -> "Esa página no existe";
            case FORBIDDEN -> "No puedes ver esto";
            default -> "Algo se ha roto";
        });
        model.addAttribute("mensaje", switch (estado) {
            case NOT_FOUND -> "La dirección que has pedido no está. Puede que el enlace "
                    + "sea viejo o que la noticia se haya retirado.";
            case FORBIDDEN -> "Esta parte del sitio no está abierta a quien no ha entrado.";
            default -> "Ha fallado algo por nuestra parte. Ya queda registrado.";
        });
        model.addAttribute("esError", true);
        return "error";
    }

    private int codigoDe(HttpServletRequest request) {
        Object valor = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        return valor instanceof Integer i ? i : 500;
    }
}
