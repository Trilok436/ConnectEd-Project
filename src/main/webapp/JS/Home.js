
document.addEventListener("DOMContentLoaded", () => {
	
let index = 0;
const slides = document.querySelectorAll(".carousel-item");
const totalSlides = slides.length;

function showSlide(n) {
  slides.forEach((slide) => {
    slide.classList.remove("active");
  });
  slides[n].classList.add("active");
  const inner = document.querySelector(".carousel-inner");
  inner.style.transform = `translateX(-${n * 100}%)`;
}

function nextSlide() {
  index = (index + 1) % totalSlides;
  showSlide(index);
}

// Auto play every 3 seconds
setInterval(nextSlide, 3000);

// Initialize first slide
showSlide(index);
});