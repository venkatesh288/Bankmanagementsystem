function validateForm(){

let name=document.getElementById("name").value;

if(name==""){

alert("Enter Customer Name");

return false;

}

alert("Account Created Successfully");

return true;

}