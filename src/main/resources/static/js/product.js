// Display dismiss button for the basket message after adding a product to the basket.
const message = document.querySelector('.basket-message');

if (message) {
  const dismissButton = message.querySelector('.dismiss-message');
  dismissButton.hidden = false; // Show the dismiss button when the message is present.
  dismissButton.addEventListener('click', () => message.remove()); // Remove message when the dismiss button is clicked.
}

// Updates the total price based on the selected quantity and unit price.
const quantityInput = document.querySelector('#quantity');
const quantityTotal = document.querySelector('#quantity-total');

if (quantityInput && quantityTotal) {
    const [dollars, cents = ''] = quantityTotal.dataset.unitPrice.split('.');
    const unitPriceInCents = BigInt(dollars) * 100n + BigInt(cents.padEnd(2, '0'));
    const totalAmount = quantityTotal.querySelector('span');
    
    function updateTotal() {
        if (!quantityInput.validity.valid) {
            quantityTotal.hidden = true;
            return; // Hide the total price if the quantity is invalid.
        }

        // Calculate the total price in cents and format it as dollars and cents.
        const totalCents = unitPriceInCents * BigInt(quantityInput.valueAsNumber);
        const totalDollars = totalCents / 100n;
        const remainingCents = String(totalCents % 100n).padStart(2, '0');
        
        totalAmount.textContent = `${totalDollars}.${remainingCents}`;
        quantityTotal.hidden = false; // Show the total price when the quantity is valid.
    }

    quantityInput.addEventListener('input', updateTotal);
    updateTotal(); // Update total on page load.
}