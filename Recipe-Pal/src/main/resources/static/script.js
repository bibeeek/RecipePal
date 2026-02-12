// Configuration
const API_BASE_URL = 'http://localhost:8081';

// State
let currentPage = 0;
let pageSize = 5;
let totalPages = 0;
let isLoggedIn = false;
let authToken = null;
let currentUsername = null;
let ingredientCount = 0;
let stepCount = 0;

// Initialize app
document.addEventListener('DOMContentLoaded', () => {
    checkLoginStatus();
    loadRecipes();
    setupEventListeners();
});

// Check if user is logged in
function checkLoginStatus() {
    const token = localStorage.getItem('authToken');
    const username = localStorage.getItem('username');

    if (token && username) {
        isLoggedIn = true;
        authToken = token;
        currentUsername = username;
        updateNavUI();
    } else {
        isLoggedIn = false;
    }
}

// Update navigation UI based on login status
function updateNavUI() {
    const authLinks = document.getElementById('authLinks');
    const userLinks = document.getElementById('userLinks');

    if (isLoggedIn) {
        authLinks.style.display = 'none';
        userLinks.style.display = 'flex';
        document.getElementById('userName').textContent = `Welcome, ${currentUsername}`;
    } else {
        authLinks.style.display = 'flex';
        userLinks.style.display = 'none';
    }
}

// Setup all event listeners
function setupEventListeners() {
    // Navigation
    document.getElementById('loginBtn').addEventListener('click', (e) => {
        e.preventDefault();
        openModal('loginModal');
    });
    document.getElementById('updateRecipeForm')
        .addEventListener('submit', handleUpdateRecipe);


    document.getElementById('signupBtn').addEventListener('click', (e) => {
        e.preventDefault();
        openModal('signupModal');
    });

    document.getElementById('logoutBtn').addEventListener('click', (e) => {
        e.preventDefault();
        logout();
    });

    document.getElementById('myRecipesBtn').addEventListener('click', (e) => {
        e.preventDefault();
        loadMyRecipes();
    });

    document.getElementById('addRecipeBtn').addEventListener('click', (e) => {
        e.preventDefault();
        openModal('addRecipeModal');
        ingredientCount = 0;
        stepCount = 0;
        document.getElementById('ingredientsList').innerHTML = '';
        document.getElementById('stepsList').innerHTML = '';
    });

    // Forms
    document.getElementById('loginForm').addEventListener('submit', handleLogin);
    document.getElementById('signupForm').addEventListener('submit', handleSignup);
    document.getElementById('addRecipeForm').addEventListener('submit', handleAddRecipe);

    // Modal switches
    document.getElementById('switchToSignup').addEventListener('click', (e) => {
        e.preventDefault();
        closeModal('loginModal');
        openModal('signupModal');
    });

    document.getElementById('switchToLogin').addEventListener('click', (e) => {
        e.preventDefault();
        closeModal('signupModal');
        openModal('loginModal');
    });

    // Add ingredient/step buttons
    document.getElementById('addIngredientBtn').addEventListener('click', addIngredientInput);
    document.getElementById('addStepBtn').addEventListener('click', addStepInput);

    // Pagination
    document.getElementById('prevBtn').addEventListener('click', previousPage);
    document.getElementById('nextBtn').addEventListener('click', nextPage);

    // Modal close buttons
    document.querySelectorAll('.close').forEach(closeBtn => {
        closeBtn.addEventListener('click', function() {
            this.closest('.modal').style.display = 'none';
        });
    });

    // Close modal on outside click
    window.addEventListener('click', function(e) {
        if (e.target.classList.contains('modal')) {
            e.target.style.display = 'none';
        }
    });
}

// Load all recipes
function loadRecipes() {
    const loading = document.getElementById('recipesLoading');
    loading.style.display = 'block';

    fetch(`${API_BASE_URL}/recipe/getAllRecipe?page=${currentPage}&size=${pageSize}`)
        .then(response => response.json())
        .then(data => {
            loading.style.display = 'none';
            displayRecipes(data.data);
            updatePagination();
        })
        .catch(error => {
            loading.style.display = 'none';
            showMessage('Error loading recipes', 'error');
            console.error('Error:', error);
        });
}

// Load user's recipes
function loadMyRecipes() {
    if (!isLoggedIn) {
        showMessage('Please login to view your recipes', 'info');
        return;
    }

    document.getElementById('recipes').style.display = 'none';
    document.getElementById('myRecipes').style.display = 'block';

    const loading = document.getElementById('myRecipesLoading');
    loading.style.display = 'block';

    fetch(`${API_BASE_URL}/recipe/userrecipe`, {
        headers: {
            'Authorization': `Bearer ${authToken}`
        }
    })
    .then(response => {
        if (!response.ok) throw new Error('Failed to load your recipes');
        return response.json();
    })
    .then(data => {
        loading.style.display = 'none';
        displayMyRecipes(data.data);
    })
    .catch(error => {
        loading.style.display = 'none';
        showMessage('Error loading your recipes', 'error');
        console.error('Error:', error);
    });
}

// Display all recipes
function displayRecipes(recipes) {
    const container = document.getElementById('recipesList');

    if (!recipes || recipes.length === 0) {
        container.innerHTML = '<p style="grid-column: 1/-1; text-align: center; padding: 2rem;">No recipes found</p>';
        return;
    }

    container.innerHTML = recipes.map(recipe => `
        <div class="recipe-card">
            <div class="recipe-card-header">
                <h3>${escapeHtml(recipe.name)}</h3>
                <div class="recipe-meta">
                    <span>${escapeHtml(recipe.category)}</span>
                    <span>${escapeHtml(recipe.region)}</span>
                </div>
            </div>
            <div class="recipe-card-body">
                <p class="recipe-description">${escapeHtml(recipe.description)}</p>
                <div class="recipe-details">
                    <span class="recipe-detail-item">⏱️ ${recipe.cookTime} min</span>
                    <span class="difficulty-badge difficulty-${recipe.difficulty.toLowerCase()}">
                        ${recipe.difficulty}
                    </span>
                </div>
                <p style="font-size: 0.85rem; color: #999;">By ${escapeHtml(recipe.createdBy)}</p>
                <button class="view-recipe-btn" onclick="viewRecipe('${recipe.name}')">View Recipe</button>
            </div>
        </div>
    `).join('');
}

// Display user's recipes
function displayMyRecipes(recipes) {
    const container = document.getElementById('myRecipesList');

    if (!recipes || recipes.length === 0) {
        container.innerHTML = '<p style="grid-column: 1/-1; text-align: center; padding: 2rem;">You haven\'t created any recipes yet</p>';
        return;
    }

    container.innerHTML = recipes.map(recipe => `
        <div class="recipe-card">
            <div class="recipe-card-header">
                <h3>${escapeHtml(recipe.name)}</h3>
                <div class="recipe-meta">
                    <span>${escapeHtml(recipe.category)}</span>
                    <span>${escapeHtml(recipe.region)}</span>
                </div>
            </div>
            <div class="recipe-card-body">
                <p class="recipe-description">${escapeHtml(recipe.description)}</p>
                <div class="recipe-details">
                    <span class="recipe-detail-item">⏱️ ${recipe.cookTime} min</span>
                    <span class="difficulty-badge difficulty-${recipe.difficulty.toLowerCase()}">
                        ${recipe.difficulty}
                    </span>
                </div>

                <button class="view-recipe-btn" onclick="viewRecipe('${recipe.name}')">View Recipe</button>

                <div class="recipe-actions">
                    <button class="btn-delete" onclick="openUpdateRecipe('${recipe.name}')">Edit</button>
                    <button class="btn-delete" onclick="deleteRecipe('${recipe.name}')">Delete</button>
                </div>
            </div>
        </div>
    `).join('');
}

async function openUpdateRecipe(recipeName) {
    try {
        const response = await fetch(
            `${API_BASE_URL}/recipe/getAllRecipe?page=0&size=1000`,
            {
                headers: {
                    'Authorization': `Bearer ${authToken}`
                }
            }
        );

        const data = await response.json();
        const recipe = data.data.find(r => r.name === recipeName);

        if (!recipe) {
            showMessage('Recipe not found', 'error');
            return;
        }

        document.getElementById('updateRecipeName').value = recipe.name;
        document.getElementById('updateRecipeDescription').value = recipe.description;
        document.getElementById('updateRecipeRegion').value = recipe.region;
        document.getElementById('updateRecipeCategory').value = recipe.category;
        document.getElementById('updateRecipeDifficulty').value = recipe.difficulty;
        document.getElementById('updateRecipeCookTime').value = recipe.cookTime;
        document.getElementById('updateRecipeNameHidden').value = recipe.name;

        openModal('updateRecipeModal');

    } catch (error) {
        showMessage('Error loading recipe for update', 'error');
        console.error(error);
    }
}

async function handleUpdateRecipe(e) {
    e.preventDefault();

    try {
        const originalName = document.getElementById('updateRecipeNameHidden').value;

        const name = document.getElementById('updateRecipeName').value.trim();
        const description = document.getElementById('updateRecipeDescription').value.trim();
        const region = document.getElementById('updateRecipeRegion').value;
        const category = document.getElementById('updateRecipeCategory').value;
        const difficulty = document.getElementById('updateRecipeDifficulty').value;
        const cookTime = parseInt(document.getElementById('updateRecipeCookTime').value);

        const response = await fetch(`${API_BASE_URL}/recipe/${originalName}`, {
            method: 'PATCH',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authToken}`
            },
            body: JSON.stringify({
                name,
                description,
                region,
                category,
                difficulty,
                cookTime
            })
        });

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText);
        }

        showMessage('Recipe updated successfully!', 'success');

        closeModal('updateRecipeModal');
        document.getElementById('updateRecipeForm').reset();

        loadMyRecipes();
        loadRecipes();

    } catch (err) {
        console.error(err);
        showMessage('Error updating recipe', 'error');
    }
}



// View recipe details
function viewRecipe(recipeName) {
    fetch(`${API_BASE_URL}/recipe/getAllRecipe?page=0&size=1000`, {
        headers: isLoggedIn ? {'Authorization': `Bearer ${authToken}`} : {}
    })
    .then(response => response.json())
    .then(data => {
        const recipe = data.data.find(r => r.name === recipeName);
        if (recipe) {
            displayRecipeDetail(recipe);
            openModal('recipeModal');
        }
    })
    .catch(error => {
        showMessage('Error loading recipe details', 'error');
        console.error('Error:', error);
    });
}

// Display recipe details in modal
function displayRecipeDetail(recipe) {
    const ingredientsHtml = recipe.ingredients.length > 0
        ? `<ul class="ingredients-list">
            ${recipe.ingredients.map(ing =>
                `<li>${escapeHtml(ing.name)} - ${ing.quantity} ${ing.unit}</li>`
            ).join('')}
        </ul>`
        : '<p>No ingredients added</p>';

    const stepsHtml = recipe.recipeSteps.length > 0
        ? `<ol class="steps-list">
            ${recipe.recipeSteps.map(step =>
                `<li><span class="step-number">${step.stepNumber}</span>${escapeHtml(step.instruction)}</li>`
            ).join('')}
        </ol>`
        : '<p>No steps added</p>';

    const detailHtml = `
        <h2>${escapeHtml(recipe.name)}</h2>
        <div class="recipe-detail-header">
            <p>${escapeHtml(recipe.description)}</p>
            <div class="recipe-detail-meta">
                <div class="recipe-detail-meta-item">
                    <span>Cook Time</span>
                    <strong>${recipe.cookTime} min</strong>
                </div>
                <div class="recipe-detail-meta-item">
                    <span>Difficulty</span>
                    <strong>${recipe.difficulty}</strong>
                </div>
                <div class="recipe-detail-meta-item">
                    <span>Region</span>
                    <strong>${escapeHtml(recipe.region)}</strong>
                </div>
                <div class="recipe-detail-meta-item">
                    <span>Category</span>
                    <strong>${escapeHtml(recipe.category)}</strong>
                </div>
            </div>
        </div>

        <div class="recipe-section">
            <h3>Ingredients</h3>
            ${ingredientsHtml}
        </div>

        <div class="recipe-section">
            <h3>Instructions</h3>
            ${stepsHtml}
        </div>

        <p style="color: #999; font-size: 0.9rem; margin-top: 2rem;">
            Created by ${escapeHtml(recipe.createdBy)}
        </p>
    `;

    document.getElementById('recipeDetail').innerHTML = detailHtml;
}

// Login handler
async function handleLogin(e) {
    e.preventDefault();

    const username = document.getElementById('loginUsername').value;
    const password = document.getElementById('loginPassword').value;

    try {
        const response = await fetch(`${API_BASE_URL}/user/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                userName: username,
                passWord: password
            })
        });

        const data = await response.json();

        if (response.ok) {
            localStorage.setItem('authToken', data.jwt);
            localStorage.setItem('username', data.userName);
            authToken = data.jwt;
            currentUsername = data.userName;
            isLoggedIn = true;
            updateNavUI();
            closeModal('loginModal');
            document.getElementById('loginForm').reset();
            showMessage('Login successful!', 'success');
        } else {
            showMessage(data.message || 'Login failed', 'error');
        }
    } catch (error) {
        showMessage('Error during login', 'error');
        console.error('Error:', error);
    }
}

// Signup handler
async function handleSignup(e) {
    e.preventDefault();

    const username = document.getElementById('signupUsername').value;
    const email = document.getElementById('signupEmail').value;
    const password = document.getElementById('signupPassword').value;

    try {
        const response = await fetch(`${API_BASE_URL}/user/signup`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                userName: username,
                email: email,
                passWord: password
            })
        });

        const data = await response.json();

        if (response.ok) {
            closeModal('signupModal');
            document.getElementById('signupForm').reset();
            showMessage('Account created! Please log in.', 'success');
            setTimeout(() => openModal('loginModal'), 1500);
        } else {
            showMessage(data.message || 'Signup failed', 'error');
        }
    } catch (error) {
        showMessage('Error during signup', 'error');
        console.error('Error:', error);
    }
}

// Add recipe handler
async function handleAddRecipe(e) {


    try {
     e.preventDefault();
        const name = document.getElementById('recipeName').value.trim();
        const description = document.getElementById('recipeDescription').value.trim();
       const region = document.getElementById('recipeRegion').value;
           const category = document.getElementById('recipeCategory').value;
           const difficulty = document.getElementById('recipeDifficulty').value;
           const cookTime = parseInt(document.getElementById('recipeCookTime').value);
        const authToken = localStorage.getItem('authToken'); // or your auth system

        if (!name || !description) {
            alert('Please enter recipe name and description');
            return;
        }

        const ingredients = getIngredientsFromDOM();
        const steps = getStepsFromDOM();

        if (ingredients.length === 0) {
            alert('Please add at least one ingredient');
            return;
        }
        if (steps.length === 0) {
            alert('Please add at least one step');
            return;
        }

        // 1️⃣ Create recipe
        const recipeResponse = await fetch(`${API_BASE_URL}/recipe`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authToken}`
            },
            body: JSON.stringify({ name, description ,region,category,difficulty,cookTime})
        });

if (!recipeResponse.ok) {
    const errorText = await recipeResponse.text();
    console.log("Backend error:", errorText);
    throw new Error(errorText);
}

        const recipeData = await recipeResponse.json();
        console.log("FULL RECIPE RESPONSE:", recipeData);

        const recipeId = recipeData.data.recipe_id;
        console.log("Recipe ID:", recipeId);


        // 2️⃣ Add ingredients
        for (let ingredient of ingredients) {
            const res = await fetch(`${API_BASE_URL}/ingredient/single/${recipeId}`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${authToken}`
                },
                body: JSON.stringify(ingredient)
            });
            if (!res.ok) throw new Error('Failed to add ingredient');
        }


       // 3️⃣ Add steps (fixed)
       if (steps.length > 0) {
           const res = await fetch(`${API_BASE_URL}/recipeStep/${recipeId}`, {
               method: 'POST',
               headers: {
                   'Content-Type': 'application/json',
                   'Authorization': `Bearer ${authToken}`
               },
               body: JSON.stringify(steps) // ✅ send all steps once
           });

           if (!res.ok) {
               const errorText = await res.text();
               console.error("Backend error adding steps:", errorText);
               throw new Error('Failed to add steps');
           }
       }


        alert('Recipe created successfully!');
        // Optionally, reset form or navigate
    } catch (err) {
        console.error(err);
        alert('Error: ' + err.message);
    }
}



// Delete recipe
async function deleteRecipe(recipeName) {
    if (!confirm('Are you sure you want to delete this recipe?')) {
        return;
    }

    try {
        const response = await fetch(`${API_BASE_URL}/recipe/user/${recipeName}`, {
            method: 'DELETE',
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });

        if (response.ok) {
            showMessage('Recipe deleted successfully', 'success');
            loadMyRecipes();
        } else {
            showMessage('Error deleting recipe', 'error');
        }
    } catch (error) {
        showMessage('Error deleting recipe', 'error');
        console.error('Error:', error);
    }
}


// Add ingredient input
function addIngredientInput() {
    const container = document.getElementById('ingredientsList');
    const id = ingredientCount++;

    const div = document.createElement('div');
    div.className = 'ingredient-item';
    div.id = `ingredient-${id}`;
    div.innerHTML = `
        <div class="ingredient-row">
            <input type="text" placeholder="Ingredient name" required>
            <input type="number" placeholder="Quantity" step="0.1" required>
            <select required>
                <option value="">Unit</option>
                <option value="TEASPOON">Teaspoon</option>
                <option value="TABLESPOON">Tablespoon</option>
                <option value="CUP">Cup</option>
                <option value="MILLILITER">Milliliter</option>
                <option value="LITER">Liter</option>
                <option value="GRAM">Gram</option>
                <option value="KILOGRAM">Kilogram</option>
                <option value="OUNCE">Ounce</option>
                <option value="POUND">Pound</option>
                <option value="PIECE">Piece</option>
                <option value="SLICE">Slice</option>
                <option value="CLOVE">Clove</option>
                <option value="BUNCH">Bunch</option>
                <option value="PINCH">Pinch</option>
            </select>
            <button type="button" class="btn-remove">Remove</button>
        </div>
    `;

    div.querySelector('.btn-remove').addEventListener('click', () => div.remove());
    container.appendChild(div);
}

// Add step input
function addStepInput() {
    const container = document.getElementById('stepsList');
    const id = stepCount++;

    const div = document.createElement('div');
    div.className = 'step-item';
    div.id = `step-${id}`;
    div.innerHTML = `
        <div style="display: grid; grid-template-columns: auto 1fr auto; gap: 0.75rem; align-items: flex-start;">
            <input type="number" placeholder="Step number" min="1" style="width: 80px;" required>
            <textarea placeholder="Step instruction" rows="2" required></textarea>
            <button type="button" class="btn-remove">Remove</button>
        </div>
    `;

    div.querySelector('.btn-remove').addEventListener('click', () => div.remove());
    container.appendChild(div);
}
function getIngredientsFromDOM() {
    const ingredients = [];
    document.querySelectorAll('#ingredientsList .ingredient-item').forEach(item => {
        const [nameInput, quantityInput, unitSelect] = item.querySelectorAll('input, select');
        if (nameInput.value && quantityInput.value && unitSelect.value) {
            ingredients.push({
                name: nameInput.value,
                quantity: parseFloat(quantityInput.value),
                unit: unitSelect.value
            });
        }
    });
    return ingredients;
}

function getStepsFromDOM() {
    const steps = [];
    document.querySelectorAll('#stepsList .step-item').forEach(item => {
        const [stepNumberInput, instructionTextarea] = item.querySelectorAll('input, textarea');
        if (stepNumberInput.value && instructionTextarea.value) {
            steps.push({
                stepNumber: parseInt(stepNumberInput.value),
                instruction: instructionTextarea.value
            });
        }
    });
    return steps;
}



// Remove ingredient input
function removeIngredient(id) {
    const element = document.getElementById(`ingredient-${id}`);
    if (element) element.remove();
}

//// Add step input field
//function addStepInput() {
//    const container = document.getElementById('stepsList');
//    const id = stepCount++;
//
//    const html = `
//        <div class="step-item" id="step-${id}">
//            <div style="display: grid; grid-template-columns: auto 1fr auto; gap: 0.75rem; align-items: flex-start;">
//                <input type="number" placeholder="Step number" min="1" style="width: 100px;" required>
//                <textarea placeholder="Step instruction" rows="2" required></textarea>
//                <button type="button" class="btn-remove" onclick="removeStep(${id})">Remove</button>
//            </div>
//        </div>
//    `;
//
//    container.innerHTML += html;
//}

// Remove step input
function removeStep(id) {
    const element = document.getElementById(`step-${id}`);
    if (element) element.remove();
}

// Pagination handlers
function previousPage() {
    if (currentPage > 0) {
        currentPage--;
        loadRecipes();
    }
}

function nextPage() {
    if (currentPage < totalPages - 1) {
        currentPage++;
        loadRecipes();
    }
}

// Update pagination UI
function updatePagination() {
    // Note: API doesn't return total pages, so we'll calculate based on results
    document.getElementById('prevBtn').disabled = currentPage === 0;
    document.getElementById('nextBtn').disabled = false; // We'll disable if no results
    document.getElementById('pageInfo').textContent = `Page ${currentPage + 1}`;
}

// Logout
function logout() {
    localStorage.removeItem('authToken');
    localStorage.removeItem('username');
    authToken = null;
    currentUsername = null;
    isLoggedIn = false;
    updateNavUI();
    document.getElementById('myRecipes').style.display = 'none';
    document.getElementById('recipes').style.display = 'block';
    currentPage = 0;
    loadRecipes();
    showMessage('You have been logged out', 'info');
}

// Modal functions
function openModal(modalId) {
    document.getElementById(modalId).style.display = 'block';
}

function closeModal(modalId) {
    document.getElementById(modalId).style.display = 'none';
}

// Show message
function showMessage(text, type) {
    const messageEl = document.getElementById('message');
    messageEl.textContent = text;
    messageEl.className = `message show ${type}`;

    setTimeout(() => {
        messageEl.classList.remove('show');
    }, 4000);
}

// Utility function to escape HTML
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}