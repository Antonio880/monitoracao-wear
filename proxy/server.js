const http = require("http");
const https = require("https");
const { URL } = require("url");

const SUPABASE_URL = process.env.SUPABASE_URL;
const SUPABASE_ANON_KEY = process.env.SUPABASE_ANON_KEY;
const PORT = 3001;

if (!SUPABASE_URL || !SUPABASE_ANON_KEY) {
  console.error("Defina SUPABASE_URL e SUPABASE_ANON_KEY como variáveis de ambiente");
  process.exit(1);
}

const server = http.createServer((req, res) => {
  const targetUrl = new URL(req.url, SUPABASE_URL);

  const options = {
    hostname: targetUrl.hostname,
    port: 443,
    path: targetUrl.pathname + targetUrl.search,
    method: req.method,
    headers: {
      ...req.headers,
      host: targetUrl.hostname,
      apikey: SUPABASE_ANON_KEY,
      authorization: `Bearer ${SUPABASE_ANON_KEY}`,
      "content-type": "application/json",
    },
  };

  delete options.headers["transfer-encoding"];

  const proxyReq = https.request(options, (proxyRes) => {
    res.writeHead(proxyRes.statusCode, proxyRes.headers);
    proxyRes.pipe(res);
  });

  proxyReq.on("error", (err) => {
    console.error("Proxy error:", err.message);
    res.writeHead(502);
    res.end("Proxy error: " + err.message);
  });

  req.pipe(proxyReq);
});

server.listen(PORT, "0.0.0.0", () => {
  console.log(`Proxy a correr em http://0.0.0.0:${PORT}`);
  console.log(`Encaminhando para ${SUPABASE_URL}`);
  console.log(`A app Wear OS deve conectar a http://10.0.2.2:${PORT}`);
});
