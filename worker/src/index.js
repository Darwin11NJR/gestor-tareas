// Worker serverless: recibe {to, subject, text} y envia el correo con Resend.
// Secretos: RESEND_API_KEY y TOKEN (clave compartida con el backend).
export default {
  async fetch(request, env) {
    if (request.method !== "POST") {
      return new Response("Worker de notificaciones activo");
    }
    if (request.headers.get("x-token") !== env.TOKEN) {
      return new Response("No autorizado", { status: 401 });
    }

    const { to, subject, text } = await request.json();

    const respuesta = await fetch("https://api.resend.com/emails", {
      method: "POST",
      headers: {
        Authorization: `Bearer ${env.RESEND_API_KEY}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        from: "Gestor de Tareas <onboarding@resend.dev>",
        to: [to],
        subject,
        text,
      }),
    });

    return new Response(respuesta.ok ? "enviado" : await respuesta.text(), {
      status: respuesta.ok ? 200 : 502,
    });
  },
};