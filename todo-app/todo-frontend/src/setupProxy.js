// Wird nur von "npm start" geladen: leitet API-Aufrufe an das Backend weiter.
const { createProxyMiddleware } = require("http-proxy-middleware");

module.exports = (app) => {
  app.use(
    createProxyMiddleware(["/todos", "/swagger-ui", "/v3/api-docs", "/openapi.yaml"], {
      target: "http://localhost:8085",
    })
  );
};
