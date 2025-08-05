window.addEventListener('online', () => {
	console.log('online');
	showMessage('😊 You are now Back to online', true); // Smile emoji
});

window.addEventListener('offline', () => {
	console.log('offline');
	showMessage('😢 You are offline! check your connection !!', false); // Sad emoji
});




function searchSuggestions(query) {
	if (query.trim() === "") {
		document.querySelector(".suggestion-box").innerHTML = "";
		return;
	}

	fetch(`/search?query=` + encodeURIComponent(query))
		.then(response => response.json())
		.then(data => {
			console.log("Fetched data:", typeof data);
			console.log(data);
			const box = document.querySelector(".suggestion-box");
			box.innerHTML = ""; // clear old suggestions
			data.forEach(item => {
				const div = document.createElement("div");
				div.className = "suggestion-item";

				// Icon
				const icon = document.createElement("i");
				icon.className = item.type === "category" ? "fas fa-folder" : "fas fa-box";
				icon.style.marginRight = "8px";
				div.appendChild(icon);

				// Text
				const text = document.createElement("span");
				text.textContent = item.name;
				div.appendChild(text);

				// Click action
				div.onclick = () => {
					const url = item.type === "category"
						? `/search/category?name=${encodeURIComponent(item.name)}`
						: `/search/product?name=${encodeURIComponent(item.name)}`;
					window.location.href = url;
				};

				box.appendChild(div);
			});
		})
		.catch(err => {
			console.error("Error:", err);
		});
}

function submitForm() {
	document.getElementById("filterForm").submit();
}

function changeQtyAndSubmit(btn, delta) {
	const input = btn.parentElement.querySelector('.qty-input');
	let currentValue = parseInt(input.value);
	if (!isNaN(currentValue)) {
		const newValue = currentValue + delta;
		if (newValue >= 1) {
			input.value = newValue;
			btn.closest("form").submit();
		}
	}
}

function toggleEdit(formId, editBtn) {
	const form = document.getElementById(formId);
	const inputs = form.querySelectorAll('input[type="text"], input[type="email"]');
	const radios = form.querySelectorAll('input[type="radio"]');
	const saveBtn = form.querySelector('.save-btn');
	const isEditing = editBtn.textContent === 'Cancel';

	// Toggle to read-only mode
	if (isEditing) {
		inputs.forEach(i => {
			i.readOnly = true;
			i.style.backgroundColor = '#f0f0f0';
			i.style.border = 'none';
		});
		radios.forEach(r => r.disabled = true);
		saveBtn.style.display = 'none';
		editBtn.textContent = 'Edit';
	} else {
		// Toggle to edit mode
		inputs.forEach(i => {
			i.readOnly = false;
			i.style.backgroundColor = '';
			i.style.border = '1px solid #ccc';
		});
		radios.forEach(r => r.disabled = false);
		saveBtn.style.display = 'inline-block';
		editBtn.textContent = 'Cancel';
	}
}

function toggleAddressForm() {
	const form = document.getElementById("addressForm");
	form.style.display = form.style.display === "none" ? "block" : "none";
}


function selectPayment(method) {
	const forms = ['cod', 'razorpay'];

	forms.forEach(f => {
		document.getElementById(`form-${f}`).classList.add('hidden');
		document.getElementById(`option-${f}`).classList.remove('active');
	});

	document.getElementById(`form-${method}`).classList.remove('hidden');
	document.getElementById(`option-${method}`).classList.add('active');
	document.getElementById('paymentMode').value = method.toUpperCase();
}




function payWithRazorpay(button) {
	const amount = parseFloat(button.getAttribute("data-amount"));
	const productId = button.getAttribute("data-product-id");
	const addressId = button.getAttribute("data-address-id");
	const productName = button.getAttribute("data-name");
	const deliveryFee = button.getAttribute("data-delivery-fee");


	const options = {
		"key": "rzp_test_4cysRgrDK9iadB", // Replace with your Razorpay Test Key ID
		"amount": amount * 100, // in paise
		"currency": "INR",
		"name": "Your Store",
		"description": productName,
		"handler": function(response) {
			fetch('/razorpay-payment', {
				method: 'POST',
				headers: { 'Content-Type': 'application/json' },
				body: JSON.stringify({
					razorpayPaymentId: response.razorpay_payment_id,
					amount: amount,
					productId: productId,
					addressId: addressId,
					deliveryFee: deliveryFee
				})
			})
				.then(res => res.json())
				.then(data => {
					orderSuccess(data.status)
				});

		},
		"prefill": {
			"name": "Samprit",
			"email": "test@example.com"
		},
		"theme": {
			"color": "#3399cc"
		}
	};

	const razorpay = new Razorpay(options);
	razorpay.open();
}

function payWithCashOnDelivery(button) {
	const amount = parseFloat(button.getAttribute("data-amount"));
	const productId = button.getAttribute("data-product-id");
	const addressId = button.getAttribute("data-address-id");
	const deliveryFee = button.getAttribute("data-delivery-fee");


	fetch('/cashondelivery-payment', {
		method: 'POST',
		headers: { 'Content-Type': 'application/json' },
		body: JSON.stringify({

			amount: amount,
			productId: productId,
			addressId: addressId,
			deliveryFee: deliveryFee
		})
	})
		.then(res => res.json())
		.then(data => {
			orderSuccess(data.status)
		});
}

function orderSuccess(status) {
	const popup = document.getElementById("payment-popup");
	const popupMsg = document.getElementById("popup-message");
	const popupIcon = document.getElementById("popup-icon");

	if (status === "success") {
		popupMsg.textContent = "🎉 Order Placed Successfully!";
		popupIcon.className = "popup-icon success";
	} else {
		popupMsg.textContent = "❌ Order Placement Failed!";
		popupIcon.className = "popup-icon failure";
	}

	popup.classList.remove("hidden");

	// Auto-hide after 3 seconds
	setTimeout(() => {
		popup.classList.add("hidden");
		popupIcon.className = "popup-icon"; // reset animation

	}, 3000);
}


function selectSize(btn) {
	document.querySelectorAll(".size-btn").forEach(b => b.classList.remove("active"));
	btn.classList.add("active");
	updateStockDisplay();
}

function selectColor(btn) {
	document.querySelectorAll(".color-btn").forEach(b => b.classList.remove("active"));
	btn.classList.add("active");
	updateStockDisplay();
}

function updateStockDisplay() {
	const selectedSize = document.querySelector(".size-btn.active")?.textContent;
	const selectedColor = document.querySelector(".color-btn.active")?.textContent;


	const stockDisplay = document.getElementById("stockDisplay");
	const priceDisplay = document.getElementById("priceDisplay");
	const buySection = document.getElementById("buy");
	const notifySection = document.getElementById("notify");
	const notifyMsg = document.getElementById("notify-msg");
	const notAvailableMsg = document.getElementById("notAvailableMsg");

	if (selectedSize && selectedColor) {
		const variant = variants.find(v => v.size === selectedSize && v.color === selectedColor);
		if (variant) {
			if (priceDisplay) priceDisplay.textContent = variant.variantPrice;
			if (stockDisplay) stockDisplay.textContent = variant.stock;

			if (variant.stock > 0) {
				if (buySection) buySection.style.display = "flex";
				if (notifySection) notifySection.style.display = "none";
				if (notifyMsg) notifyMsg.style.display = "none";
				if (notAvailableMsg) notAvailableMsg.style.display = "none";
			} else {
				if (buySection) buySection.style.display = "none";
				if (notifySection) notifySection.style.display = "flex";
				if (notifyMsg) notifyMsg.style.display = "block";
				if (notAvailableMsg) notAvailableMsg.style.display = "none";
			}

		} else {
			if (stockDisplay) stockDisplay.textContent = "0 (Not Available)";
			if (priceDisplay) priceDisplay.textContent = "--";
			if (buySection) buySection.style.display = "none";
			if (notifySection) notifySection.style.display = "none";
			if (notifyMsg) notifyMsg.style.display = "none";
			if (notAvailableMsg) notAvailableMsg.style.display = "flex";
		}
	}
}

document.addEventListener("DOMContentLoaded", () => {
	updateStockDisplay();
});
async function buyNow() {
	const selectedSize = document.querySelector(".size-btn.active")?.textContent?.trim();
	const selectedColor = document.querySelector(".color-btn.active")?.textContent?.trim();

	if (!selectedSize || !selectedColor) {
		await showMessage("Please select size and color first.",false);
		return;
	}

	const variant = variants.find(v => v.size === selectedSize && v.color === selectedColor);

	if (variant) {
		window.location.href = `/checkout/${variant.variantId}`;
	} else {
		showMessage("This variant is not available.",false);
	}
}


function submitNotifyRequest() {
	const selectedSize = document.querySelector(".size-btn.active")?.textContent?.trim();
	const selectedColor = document.querySelector(".color-btn.active")?.textContent?.trim();

	if (!selectedSize || !selectedColor) {
		showMessage("Please select size and color first.",false);
		return;
	}

	const variant = variants.find(v => v.size === selectedSize && v.color === selectedColor);

	if (!variant) {
		showMessage("Variant not found.",false);
		return;
	}

	const variantId = variant.variantId;

	// Send POST request to server to save notification
	fetch('/notify-me', {
		method: 'POST',
		headers: {
			'Content-Type': 'application/json'
		},
		body: JSON.stringify({ variantId: variantId })
	})
		.then(response => response.text())
		.then(msg => {
			showMessage(msg,true);
		})
		.catch(() => {
			showMessage("Error submitting notification request.",false);
		});
}





function toggleWishlist(icon) {
	const productId = icon.dataset.productId;
	const isInWishlist = icon.classList.contains("fas"); // filled heart

	const url = isInWishlist
		? `/wishlist/remove/${productId}`
		: `/wishlist/add/${productId}`;
	const method = 'POST';

	fetch(url, {
		method: method,
		headers: {
			'X-Requested-With': 'XMLHttpRequest'
		}
	})
		.then(response => {
			if (response.ok) {
				if (isInWishlist) {
					// Change to outlined heart
					icon.classList.remove("fas");
					icon.classList.add("far");
					showMessage("Removed from wishlist.",true);
				} else {
					// Change to filled heart
					icon.classList.remove("far");
					icon.classList.add("fas");
					showMessage("Added to wishlist.",true);
				}
			} else {
				showMessage("Failed to update wishlist.",false);
			}
		})
		.catch(error => {
			console.error("Error:", error);
			showMessage("Error updating wishlist.",false);
		});
}




async function deleteWishlistItem(id) {
	if (!confirm('Remove this product from wishlist?')) return;

	try {
		console.log(id);
		const res = await fetch(`/wishlist/remove/${id}`, {
			method: 'POST',
			headers: {
				'X-Requested-With': 'XMLHttpRequest'
			}
		});

		const msg = await res.text();
		await showMessage(msg, true);
		location.reload();

	} catch (err) {
		await showMessage('Failed to delete item', false);
		console.error(err);
	}
}










function toggleMenu(button) {
	const menu = button.nextElementSibling;
	const allMenus = document.querySelectorAll('.menu-options');
	allMenus.forEach(m => {
		if (m !== menu) m.style.display = 'none';
	});
	menu.style.display = menu.style.display === 'block' ? 'none' : 'block';
}



function editAddress(button) {
	const form = document.getElementById("addressForm");

	// Set values using data-* attributes
	document.getElementById("addressId").value = button.getAttribute("data-id");
	document.getElementById("name").value = button.getAttribute("data-name");
	document.getElementById("locality").value = button.getAttribute("data-locality");
	document.getElementById("addressLine").value = button.getAttribute("data-addressLine");
	document.getElementById("city").value = button.getAttribute("data-city");
	document.getElementById("state").value = button.getAttribute("data-state");
	document.getElementById("landmark").value = button.getAttribute("data-landmark");
	document.getElementById("mobileNumber").value = button.getAttribute("data-mobile");
	document.getElementById("optionalMobileNumber").value = button.getAttribute("data-altmobile");
	document.getElementById("pincode").value = button.getAttribute("data-pincode");



	// Show the form
	form.style.display = "block";
}




async function deleteAddress(button) {
    if (!confirm('Are you sure you want to delete this address?')) return;

    const id = button.getAttribute("data-id");

    try {
        const response = await fetch(`/profile/address/delete/${id}`, {
            method: 'POST',
            headers: {
                'X-Requested-With': 'XMLHttpRequest',
                'Content-Type': 'application/json'
            }
        });

        const message = await response.text();

        if (response.ok) {
            await showMessage(message, true); // success message
            location.reload(); // reload or remove element from DOM
        } else {
            showMessage(message, false); // error message from server
        }
    } catch (error) {
        console.error('Error:', error);
        showMessage('Something went wrong', false);
    }
}



let navpopup = document.getElementById("nav-popup");
let navTrigger = document.getElementById("user-nav");
let timeoutId = null;

function displayPopup() {
	navTrigger.classList.add('nav-animation');
	navpopup.style.display = 'flex';

	// Cancel any previously scheduled close
	if (timeoutId) {
		clearTimeout(timeoutId);
		timeoutId = null;
	}
}

function closePopup() {
	timeoutId = setTimeout(() => {
		// Only close if neither the trigger nor the popup is being hovered
		if (!navpopup.matches(':hover') && !navTrigger.matches(':hover')) {
			navpopup.style.display = 'none';
			navTrigger.classList.remove('nav-animation');
		}
	}, 1000);
}
function closePopupfast() {
	navpopup.style.display = 'none';
	navTrigger.classList.remove('nav-animation');

}


// Keep popup open if hovering over it
navpopup.addEventListener('mouseenter', () => {
	if (timeoutId) clearTimeout(timeoutId);
});

navpopup.addEventListener('mouseleave', () => {
	closePopupfast();
});

// Also keep popup open if hovering over nav link
navTrigger.addEventListener('mouseenter', () => {
	if (timeoutId) clearTimeout(timeoutId);
	displayPopup();
});
navTrigger.addEventListener('mouseleave', () => {
	setTimeout(() => {
		// If the mouse didn't move to the popup, close it fast
		if (!navpopup.matches(':hover') && !navTrigger.matches(':hover')) {
			closePopupfast();
		} else {
			// Else just schedule a delayed close
			closePopup();
		}
	}, 100); // Small delay (100ms) to detect user moving into popup
});




async function cancelOrder(button) {
    const id = button.getAttribute("data-id");

    try {
        const response = await fetch(`/order/cancel/${id}`, {
            method: 'POST'
        });

        const message = await response.text();

        if (response.ok) {
            await showMessage(message, true);
            location.reload();
        } else {
            showMessage(message, false);
        }

    } catch (error) {
        console.error('Error:', error);
        showMessage("Something went wrong. Try again!", false);
    }
}



document.getElementById("changeAddressForm").addEventListener("submit", async function(e) {
    e.preventDefault(); // Prevent normal form submit

    let formData = new FormData(this);

    try {
        let res = await fetch("/change-address/order", {
            method: "POST",
            body: formData
        });

        if (!res.ok) throw new Error("Failed to update address");

        await showMessage("Address updated successfully!", true);
        window.location.reload();

    } catch (err) {
        console.error(err);
       await showMessage("Error updating address",false);
    }
});


function changeAddress()
{
	document.getElementById('change-address-popup').style.display='block'
}


function showMessage(msg, isSuccess) {
	return new Promise((resolve) => {
		const msgDiv = isSuccess ? document.getElementById("successMsg") : document.getElementById("errorMsg");
		msgDiv.textContent = msg;
		msgDiv.style.display = "block";
		msgDiv.style.opacity = 1;
		msgDiv.style.transition = "opacity 1s ease";

		setTimeout(() => {
			msgDiv.style.opacity = 0;
		}, 3000);

		setTimeout(() => {
			msgDiv.style.display = "none";
			resolve(); // Proceed after message hides
		}, 4000); // total 3s visible + 1s fade
	});
}