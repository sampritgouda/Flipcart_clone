
function deleteUser(button) {
	const userId = button.getAttribute("data-user-id");
	console.log(userId)
	if (!confirm("Are you sure you want to delete this user?")) return;

	fetch(`/admin/user/delete/${userId}`, {
		method: 'POST',
		headers: {
			'X-Requested-With': 'XMLHttpRequest'
		}
	})
		.then(async response => {
			const message = await response.text();

			const successDiv = document.getElementById("successMsg");
			const errorDiv = document.getElementById("errorMsg");

			if (response.ok) {
				successDiv.innerText = message;
				successDiv.style.display = "block";
				errorDiv.style.display = "none";

				// auto-hide success message after 3 seconds
				setTimeout(() => {
					successDiv.style.display = "none";
					window.location.reload(); // optional reload after success
				}, 3000);
			} else {
				errorDiv.innerText = message;
				errorDiv.style.display = "block";
				successDiv.style.display = "none";

				// auto-hide error message after 5 seconds
				setTimeout(() => {
					errorDiv.style.display = "none";
				}, 5000);
			}
		})
		.catch(error => {
			const errorDiv = document.getElementById("errorMsg");
			errorDiv.innerText = "An error occurred while deleting the user.";
			errorDiv.style.display = "block";

			setTimeout(() => {
				errorDiv.style.display = "none";
			}, 5000);
		});
}



function submitUserForm() {
	const form = document.getElementById("addUserForm");
	const successDiv = document.getElementById("successMsg");
	const errorDiv = document.getElementById("errorMsg");

	const formData = {
		firstname: form.querySelector('[name="firstname"]').value,
		lastName: form.querySelector('[name="lastName"]').value,
		emailAdress: form.querySelector('[name="emailAdress"]').value,
		mobileNumber: form.querySelector('[name="mobileNumber"]').value,
		gender: form.querySelector('[name="gender"]').value,
		role: form.querySelector('[name="role"]').value,
		enabled: form.querySelector('[name="enabled"]').value === "true"
	};

	fetch('/admin/user/add', {
		method: 'POST',
		headers: {
			'Content-Type': 'application/json',
			'X-Requested-With': 'XMLHttpRequest'
		},
		body: JSON.stringify(formData)
	})
		.then(async (response) => {
			if (response.ok) {
				successDiv.style.display = 'block';
				successDiv.innerText = 'User added successfully.';
				setTimeout(() => {
					window.location.href = '/admin/users';
				}, 3000);
			} else {
				// Try to extract error message from JSON if sent
				const errorText = await response.text(); // fallback in case JSON fails
				throw new Error(errorText || 'Server error');
			}
		})
		.catch(error => {
			errorDiv.style.display = "block";
			errorDiv.innerText = error.message || 'Failed to add user.';
			setTimeout(() => {
				errorDiv.style.display = "none";
			}, 3000);
		});
}


function searchUsers() {
	const input = document.getElementById("userSearchInput");
	const filter = input.value.toLowerCase();
	const table = document.querySelector(".users-table");
	const rows = table.getElementsByTagName("tr");

	for (let i = 1; i < rows.length; i++) { // skip header row (index 0)
		const nameCell = rows[i].getElementsByTagName("td")[1]; // Full Name column
		const emailCell = rows[i].getElementsByTagName("td")[2]; // Email column

		if (nameCell && emailCell) {
			const nameText = nameCell.textContent.toLowerCase();
			const emailText = emailCell.textContent.toLowerCase();

			if (nameText.includes(filter) || emailText.includes(filter)) {
				rows[i].style.display = "";
			} else {
				rows[i].style.display = "none";
			}
		}
	}
}


function confirmDelete(id) {
	if (confirm("Are you sure you want to delete this product?")) {
		window.location.href = `/admin/product/delete/${id}`;
	}
}

function filterProducts() {
	const searchValue = document.getElementById("searchInput").value.toLowerCase();
	const categoryValue = document.getElementById("categoryFilter").value.toLowerCase();
	const rows = document.querySelectorAll("#productTable tbody tr");

	rows.forEach(row => {
		const name = row.querySelector(".product-name").innerText.toLowerCase();
		const category = row.querySelector(".product-category").innerText.toLowerCase();

		const nameMatch = name.includes(searchValue);
		const categoryMatch = categoryValue === "" || category === categoryValue;

		row.style.display = (nameMatch && categoryMatch) ? "" : "none";
	});
}



async function saveProduct() {
	const product = {
		id: document.getElementById("id").value || null,
		name: document.getElementById("name").value,
		description: document.getElementById("description").value,
		price: document.getElementById("price").value,
		discount: document.getElementById("discount").value,
		brand: document.getElementById("brand").value,
		highlights: document.getElementById("highlights").value,
		rating: document.getElementById("rating").value,
		imageUrl: document.getElementById("imageUrl").value,
		available: document.getElementById("available").value,
	};

	const categoryId = document.getElementById("categoryId").value;

	const payload = {
		product: product,
		categoryId: categoryId
	};

	try {
		const response = await fetch('/admin/product/save', {
			method: 'POST',
			headers: {
				'Content-Type': 'application/json',
				'X-Requested-With': 'XMLHttpRequest'
			},
			body: JSON.stringify(payload)
		});

		if (response.ok) {
			await showMessage("Product saved successfully!", true);
			window.location.reload()
		} else {
			const err = await response.text();
			showMessage("Error: " + err, false);
		}
	} catch (error) {
		showMessage("Request failed: " + error.message, false);
	}
}




function confirmDelete(productId) {
	if (!confirm("Are you sure you want to delete this product?")) return;

	fetch(`/admin/product/delete/${productId}`, {
		method: 'POST',
		headers: {
			'X-Requested-With': 'XMLHttpRequest'
		}
	})
		.then(response => {
			if (response.ok) {
				showMessage("Product deleted successfully!", true);
			} else {
				return response.text().then(text => {
					showMessage(text || "Failed to delete product.", false);
				});
			}
		})
		.catch(error => {
			console.error("Error deleting product:", error);
			showMessage("Something went wrong while deleting the product.", false);
		});
}





async function deleteVariant(variantId, productId) {
	if (!confirm("Delete this variant?")) return;

	try {
		const response = await fetch(`/admin/product/${productId}/variants/delete/${variantId}`, {
			method: 'POST',
			headers: {
				'X-Requested-With': 'XMLHttpRequest'
			}
		});

		if (response.ok) {
			await showMessage("Variant deleted successfully!", true);
			window.location.reload(); // reload after message fades
		} else {
			const text = await response.text();
			await showMessage(text || "Failed to delete variant.", false);
		}
	} catch (error) {
		console.error(error);
		await showMessage("Error occurred while deleting.", false);
	}
}






let isEditMode = false;

function editVariant(button) {
	const id = button.getAttribute("data-id");
	const color = button.getAttribute("data-color");
	const size = button.getAttribute("data-size");
	const price = button.getAttribute("data-price");
	const discount = button.getAttribute("data-discount");
	const stock = button.getAttribute("data-stock");

	// Now set the values in the form fields
	document.getElementById("variantId").value = id;
	document.getElementById("color").value = color;
	document.getElementById("size").value = size;
	document.getElementById("variantPrice").value = price;
	document.getElementById("discount").value = discount;
	document.getElementById("stock").value = stock;
	isEditMode = true;
}

function submitVariant() {
	const productId = document.getElementById("productId").value;
	const variantId = document.getElementById("variantId").value;
	const color = document.getElementById("color").value;
	const size = document.getElementById("size").value;
	const variantPrice = document.getElementById("variantPrice").value;
	const discount = document.getElementById("discount").value;
	const stock = document.getElementById("stock").value;

	const payload = { color, size, variantPrice, discount, stock };

	const url = isEditMode
		? `/admin/product/${productId}/variants/update/${variantId}`
		: `/admin/product/${productId}/variants/add`;

	fetch(url, {
		method: 'POST',
		headers: {
			'Content-Type': 'application/json',
			'X-Requested-With': 'XMLHttpRequest'
		},
		body: JSON.stringify(payload)
	})
		.then(res =>
			res.text().then(msg => ({
				ok: res.ok,
				msg
			}))
		)
		.then(({ ok, msg }) => {
			if (ok) {
				showMessage(msg, true);
				setTimeout(() => location.reload(), 1000);
			} else {
				showMessage(msg, false);
			}
		})
		.catch(err => {
			console.error(err);
			showMessage("Something went wrong.", false);
		});


	isEditMode = false;
	document.getElementById("variantForm").reset();
	document.getElementById("variantId").value = "";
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


function deleteAddress(button) {
	if (!confirm('Are you sure you want to delete this address?')) return;

	const id = button.getAttribute("data-id");

	fetch(`/profile/address/delete/${id}`, {
		method: 'POST',
		headers: {
			'X-Requested-With': 'XMLHttpRequest',
			'Content-Type': 'application/json'
		}
	})
		.then(response => {
			return response.text().then(message => {
				if (response.ok) {
					alert(message); // success message
					location.reload(); // reload or remove element from DOM
				} else {
					alert(message); // error message from server
				}
			});
		})
		.catch(error => {
			console.error('Error:', error);
			alert('Something went wrong');
		});
}






document.querySelectorAll('.status-form').forEach(form => {
	form.addEventListener('submit', async function(e) {
		e.preventDefault();
		document.getElementById('loder').style.display = 'flex'
		const orderId = form.getAttribute('data-order-id');
		const status = form.querySelector('select[name="status"]').value;

		try {
			const response = await fetch(`/admin/order/update-status/${orderId}`, {
				method: 'POST',
				headers: {
					'Content-Type': 'application/json',
					'X-Requested-With': 'XMLHttpRequest'
				},
				body: JSON.stringify({ status })
			});

			const result = await response.text();
			document.getElementById('loder').style.display = 'none'

			if (response.ok) {

				showMessage('Order status updated successfully!', true);
			} else {
				showMessage('Failed to update: ' + result, false);
			}
		} catch (err) {
			console.error(err);
			showMessage('Error updating order status.', false);
		}
	});
});

