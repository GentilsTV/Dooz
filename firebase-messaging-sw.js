importScripts("https://www.gstatic.com/firebasejs/10.14.1/firebase-app-compat.js");
importScripts("https://www.gstatic.com/firebasejs/10.14.1/firebase-messaging-compat.js");

firebase.initializeApp({
  apiKey: "AIzaSyDYQ5djtamYRXkzL_tYKYO8-LVnz3QerFw",
  authDomain: "dooz-59d92.firebaseapp.com",
  projectId: "dooz-59d92",
  storageBucket: "dooz-59d92.firebasestorage.app",
  messagingSenderId: "534453601884",
  appId: "1:534453601884:web:21f21faca4fa0e475c4899"
});

const messaging = firebase.messaging();

messaging.onBackgroundMessage((payload) => {
  const data = payload.data || {};
  const isCall = data.type === "call";
  const title = payload.notification?.title || data.title || (isCall ? "Appel entrant Dooz" : "Nouveau message Dooz");
  const options = {
    body: payload.notification?.body || data.body || "",
    icon: "./favicon.png",
    badge: "./favicon.png",
    tag: isCall ? "dooz-call" : "dooz-msg",
    renotify: true,
    requireInteraction: isCall,
    vibrate: isCall ? [700, 250, 700, 250, 700, 250, 700] : [250, 100, 250],
    data: { url: "./", ...data },
    actions: isCall
      ? [
          { action: "accept", title: "Répondre" },
          { action: "decline", title: "Refuser" }
        ]
      : [{ action: "open", title: "Ouvrir" }]
  };
  self.registration.showNotification(title, options);
});

self.addEventListener("notificationclick", (event) => {
  event.notification.close();
  const targetUrl = event.notification.data?.url || "./";
  event.waitUntil(
    clients.matchAll({ type: "window", includeUncontrolled: true }).then((list) => {
      for (const client of list) {
        if ("focus" in client) return client.focus();
      }
      return clients.openWindow(targetUrl);
    })
  );
});
