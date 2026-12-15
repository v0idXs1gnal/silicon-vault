// Dismiss button for the basket message after adding a product to the basket.
const message = document.querySelector('.basket-message');

if (message) {
  const dismissButton = message.querySelector('.dismiss-message');
  dismissButton.hidden = false;
  dismissButton.addEventListener('click', () => message.remove());
}