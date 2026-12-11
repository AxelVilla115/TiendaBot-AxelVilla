const express = require('express');
const app = express();

// Porcentaje de descuento por categoria (documentado en el README)
const PORCENTAJES = { electronica: 10, ropa: 15, hogar: 20, libros: 5 };

const normalizar = (s) =>
  String(s || '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').trim().toLowerCase();

// Endpoint 1: calcula el descuento
app.get('/descuento', (req, res) => {
  const precio = Number(req.query.precio);
  const categoria = req.query.categoria;
  if (!Number.isFinite(precio) || precio < 0 || !categoria) {
    return res.status(400).json({ error: 'Parametros requeridos: precio (>=0) y categoria' });
  }
  const porcentaje = PORCENTAJES[normalizar(categoria)] ?? 0;
  const precioFinal = Math.round(precio * (100 - porcentaje)) / 100;
  res.json({ categoria, porcentaje, precioOriginal: precio, precioFinal });
});

// Endpoint 2: salud del servicio
app.get('/health', (req, res) => res.json({ status: 'ok' }));

const port = process.env.PORT || 3000;
app.listen(port, () => console.log(`Servicio de descuentos en puerto ${port}`));
