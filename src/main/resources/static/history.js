const gallery = document.getElementById("gallery");

async function loadGallery() {
  const response = await fetch("/api/detections");
  const items = await response.json();

  if (items.length === 0) {
    gallery.innerHTML = '<p class="empty">Brak zapisanych wykryć</p>';
    return;
  }

  for (const d of items) {
    const card = document.createElement("div");
    card.className = "thumb";
    const canvas = document.createElement("canvas");
    const date = document.createElement("p");
    date.textContent = new Date(d.createdAt).toLocaleString("pl-PL");
    card.append(canvas, date);
    gallery.append(card);

    const img = new Image();
    img.onload = () => {
      canvas.width = img.naturalWidth;
      canvas.height = img.naturalHeight;
      const ctx = canvas.getContext("2d");
      ctx.drawImage(img, 0, 0);
      const r = Math.max(2, canvas.width / 150);
      ctx.fillStyle = "red";
      for (const p of d.points) {
        ctx.beginPath();
        ctx.arc(p.x, p.y, r, 0, Math.PI * 2);
        ctx.fill();
      }
    };
    img.src = `/api/detections/${d.id}/image`;
  }
}

loadGallery();