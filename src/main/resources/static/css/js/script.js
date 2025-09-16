console.log("Script loaded")

let currentTheme = getTheme();
changeTheme();

//TODO;
function changeTheme(){
//set theme to web page
    document.querySelector("html").classList.add(currentTheme);
    const changeThemeButton = document.querySelector("#change_theme_button");
    //Change the text of button
    changeThemeButton.querySelector("span").textContent = currentTheme === "light" ? "Dark" : "Light";
    changeThemeButton.addEventListener("click", (event)=>{
        const oldTheme = currentTheme;
        console.log("change theme button clicked");
        if(currentTheme==="dark"){
            //Theme to light
            currentTheme="light";
        }
        else{
            currentTheme="dark";
        }
        //Update theme to local storage
        setTheme(currentTheme);
        //Remove the current theme
        document.querySelector("html").classList.remove(oldTheme);
        //Set the theme
        document.querySelector("html").classList.add(currentTheme);
    });
}

//Set theme to local storage
function setTheme(theme){
localStorage.setItem("theme", theme);
}

//get theme from local storage
function getTheme(){
    let theme = localStorage.getItem("theme");
    if(theme) return theme;
    else return "light";
}