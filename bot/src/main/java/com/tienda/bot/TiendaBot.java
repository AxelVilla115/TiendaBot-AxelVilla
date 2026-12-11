package com.tienda.bot;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.math.BigDecimal;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class TiendaBot extends TelegramLongPollingBot {
    private final String username;
    private final ApiClient api;
    private final ObjectMapper mapper = new ObjectMapper();

    public TiendaBot(String token, String username, ApiClient api) {
        super(token);
        this.username = username;
        this.api = api;
    }

    @Override
    public String getBotUsername() { return username; }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) return;
        String texto = update.getMessage().getText().trim();
        String chatId = update.getMessage().getChatId().toString();

        String respuesta;
        try {
            respuesta = procesar(texto);
        } catch (IOException | InterruptedException e) {
            respuesta = "⚠️ La API no responde en este momento. Intenta de nuevo en unos minutos.";
        } catch (Exception e) {
            respuesta = "⚠️ Ocurrió un error inesperado: " + e.getMessage();
        }
        enviar(chatId, respuesta);
    }

    private void enviar(String chatId, String texto) {
        if (texto.length() > 4000) texto = texto.substring(0, 4000) + "\n…(recortado)";
        try {
            execute(SendMessage.builder().chatId(chatId).text(texto).build());
        } catch (TelegramApiException e) {
            System.err.println("Error enviando mensaje: " + e.getMessage());
        }
    }

    private String procesar(String texto) throws IOException, InterruptedException {
        String[] partes = texto.split("\\s+", 2);
        String cmd = partes[0].toLowerCase().replaceFirst("^/", "").replaceFirst("@.*$", "");
        String args = partes.length > 1 ? partes[1].trim() : "";
        return switch (cmd) {
            case "start", "ayuda", "help" -> ayuda();
            case "listar" -> listar();
            case "buscar" -> buscar(args);
            case "categorias" -> categorias();
            case "agregar" -> agregar(args);
            default -> "No entendí ese comando.\n\n" + ayuda();
        };
    }

    private String ayuda() {
        return "🛒 Tienda en línea\n\n"
                + "listar → todos los productos\n"
                + "buscar <id> → un producto por id\n"
                + "categorias → categorías con sus productos\n"
                + "agregar nombre;precio;categoriaId → crea un producto\n"
                + "   ej: agregar Mouse gamer;450.50;1";
    }

    private String listar() throws IOException, InterruptedException {
        ApiClient.Resp r = api.get("/productos");
        if (r.status() != 200) return "Error de la API (" + r.status() + ")";
        JsonNode arr = mapper.readTree(r.body());
        if (arr.isEmpty()) return "No hay productos registrados.";
        StringBuilder sb = new StringBuilder("🛍️ Productos:\n\n");
        for (JsonNode p : arr) sb.append(formato(p)).append("\n\n");
        return sb.toString().trim();
    }

    private String buscar(String args) throws IOException, InterruptedException {
        long id;
        try { id = Long.parseLong(args); }
        catch (NumberFormatException e) { return "Uso: buscar <id>   (el id debe ser un número)"; }
        ApiClient.Resp r = api.get("/productos/" + id);
        if (r.status() == 404) return "❌ No existe un producto con id " + id;
        if (r.status() != 200) return "Error de la API (" + r.status() + ")";
        return formato(mapper.readTree(r.body()));
    }

    private String categorias() throws IOException, InterruptedException {
        ApiClient.Resp r = api.get("/categorias");
        if (r.status() != 200) return "Error de la API (" + r.status() + ")";
        JsonNode arr = mapper.readTree(r.body());
        if (arr.isEmpty()) return "No hay categorías.";
        StringBuilder sb = new StringBuilder();
        for (JsonNode c : arr) {
            sb.append("📂 ").append(c.path("nombre").asText())
              .append(" (id ").append(c.path("id").asLong()).append(")\n");
            JsonNode prods = c.path("productos");
            if (prods.isEmpty()) sb.append("   (sin productos)\n");
            for (JsonNode p : prods) {
                sb.append("   • #").append(p.path("id").asLong()).append(" ")
                  .append(p.path("nombre").asText()).append(" → ").append(precioFinalTexto(p)).append("\n");
            }
            sb.append("\n");
        }
        return sb.toString().trim();
    }

    private String agregar(String args) throws IOException, InterruptedException {
        String uso = "Uso: agregar nombre;precio;categoriaId\nEj: agregar Mouse gamer;450.50;1";
        String[] t = args.split(";");
        if (t.length != 3) return uso;
        String nombre = t[0].trim();
        BigDecimal precio;
        long categoriaId;
        try {
            precio = new BigDecimal(t[1].trim());
            categoriaId = Long.parseLong(t[2].trim());
        } catch (NumberFormatException e) {
            return "Precio o categoriaId inválidos.\n" + uso;
        }
        ObjectNode body = mapper.createObjectNode();
        body.put("nombre", nombre);
        body.put("precio", precio);
        body.put("categoriaId", categoriaId);

        ApiClient.Resp r = api.post("/productos", mapper.writeValueAsString(body));
        return switch (r.status()) {
            case 201 -> "✅ Producto creado:\n" + formato(mapper.readTree(r.body()));
            case 400 -> "❌ Datos inválidos: " + mensajeError(r.body());
            case 401 -> "🔒 Credenciales inválidas (revisa credenciales.txt).";
            default -> "Error de la API (" + r.status() + ")";
        };
    }

    private String mensajeError(String body) {
        try {
            JsonNode n = mapper.readTree(body);
            if (n.hasNonNull("error")) return n.get("error").asText();
            if (n.hasNonNull("message")) return n.get("message").asText();
        } catch (IOException ignored) { }
        return body;
    }

    private String precioFinalTexto(JsonNode p) {
        if (p.hasNonNull("precioFinal")) {
            return "$" + p.get("precioFinal").decimalValue().toPlainString()
                    + " (-" + p.get("descuentoPorcentaje").decimalValue().stripTrailingZeros().toPlainString() + "%)";
        }
        return "$" + p.path("precio").decimalValue().toPlainString() + " (descuento no disponible)";
    }

    private String formato(JsonNode p) {
        return "#" + p.path("id").asLong() + " " + p.path("nombre").asText()
                + "\n   Categoría: " + p.path("categoria").asText()
                + "\n   Precio: $" + p.path("precio").decimalValue().toPlainString()
                + "\n   Precio final: " + precioFinalTexto(p);
    }
}
