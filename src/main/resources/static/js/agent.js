function updateDateTime() {
	const now = new Date();
	document.getElementById('datetime').innerText = now.toLocaleString();
}

updateDateTime();
setInterval(updateDateTime, 1000);

async function sendOtp(orderId, option) {

	document.getElementById('loder').style.display = 'flex';
	try {
		const res = await fetch(`/agent/send-otp/${orderId}`, {
			method: 'POST',
			headers: {
				'Content-Type': 'application/json',
				'X-Requested-With': 'XMLHttpRequest'
			},
			body: JSON.stringify({ option })
		});
		document.getElementById('loder').style.display = 'none';

		if (res.ok) {
			document.getElementById('otpOrderId').value = orderId;
			if (option == 'DELIVER') {
				document.getElementById('otpBox').style.display = 'block';
			}
			else {

				document.getElementById('otp-section').style.display = 'block';

			}
		} else {
			showMessage("Failed to send OTP", false);
		}
	} catch (err) {
		console.error(err);
		showMessage("Error sending OTP", false);
	}
}

async function verifyOtp() {
	document.getElementById('loder').style.display = 'flex';
	const orderId = document.getElementById('otpOrderId').value;
	const otp = document.getElementById('otpInput').value;

	if (!otp) {
		alert("Please enter OTP");
		return;
	}

	try {
		const res = await fetch('/agent/delivery-order', {
			method: 'POST',
			headers: {
				'Content-Type': 'application/json',
				'X-Requested-With': 'XMLHttpRequest'
			},
			body: JSON.stringify({ orderId, otp })
		});

		const result = await res.text();
		document.getElementById('loder').style.display = 'none';

		if (result === 'success') {

			await showMessage('Order marked as delivered!', true);
			location.reload();
		} else {
			showMessage("Invalid OTP. Please try again.", false);
		}
	} catch (err) {
		console.error(err);
		showMessage("Error verifying OTP", false);
	}
}

function cancelOtp(option) {
	if (option == 'DELIVER') {
		document.getElementById('otpBox').style.display = 'none';
		document.getElementById('otpOrderId').value = '';
		document.getElementById('otpInput').value = '';
	}
	else {
		document.getElementById('cancel-options').style.display = 'none';
		document.getElementById('order-id-cancel').value = '';
		document.getElementById('otp-input-cancel').value = '';

	}
}


function showCancelOptions(orderId) {
	console.log(orderId)
	document.getElementById('order-id-cancel').value = orderId
	document.getElementById('cancel-options').style.display = 'block';
}

function cancelsendOtp() {
	const orderId = document.getElementById('order-id-cancel').value
	sendOtp(orderId, 'CANCEL')
}


async function confirmCancelOrder() {
	const orderId = document.getElementById('order-id-cancel').value;
	const reason = document.getElementById("cancel-reason").value;
	const otp = document.getElementById("otp-input-cancel").value;

	if (!reason) {
		alert("Please select a cancel reason.");
		return;
	}

	if (!otp) {
		alert("Please enter OTP.");
		return;
	}

	// Show loader
	document.getElementById('loder').style.display = 'flex';

	try {
		const res = await fetch('/agent/cancel-order', {
			method: 'POST',
			headers: {
				'Content-Type': 'application/json',
				'X-Requested-With': 'XMLHttpRequest'
			},
			body: JSON.stringify({ orderId, cancelReason: reason, otp })
		});

		const result = await res.text();

		// Hide loader
		document.getElementById('loder').style.display = 'none';

		if (result === 'success') {
			await showMessage('Order cancelled successfully.', true);
			location.reload();
		} else {
			showMessage(result || 'Failed to cancel order.', false);
		}
	} catch (err) {
		console.error(err);
		document.getElementById('loder').style.display = 'none';
		showMessage("An error occurred while cancelling the order.", false);
	}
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

document.getElementById('statusSwitch').addEventListener('change', function() {
	let status = this.value; // online / offline

	fetch('/agent/update-status', {
		method: 'POST',
		headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
		body: 'status=' + encodeURIComponent(status)
	})
		.then(response => {
			if (!response.ok) throw new Error("Status update failed");
			return response.text();
		})
		.then(data => {
			console.log('Status updated:', data);
		})
		.catch(err => console.error('Error:', err));
});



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

