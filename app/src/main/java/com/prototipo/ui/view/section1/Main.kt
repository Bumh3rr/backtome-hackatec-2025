package com.prototipo.ui.view.section1

fun main(){
    val dog = Dog("Rex", 3, "Labrador")
    val cat = Cat("Mittens", 2, "Tabby")

    val llamarDog = LlamarAnimal(dog)
    val llamarCat = LlamarAnimal(cat)

    when (val dm = llamarDog.animal) {
        is Dog -> println("It's a Dog named ${llamarDog.animal.name}")
        is Cat -> println("It's a Cat named ${llamarDog.animal.name} color:${llamarDog.animal.color}")
        else -> println("Unknown Animal")
    }

    println("Dog: ${llamarDog.animal.name}, Age: ${llamarDog.animal.age}, Breed: ${(llamarDog.animal as Dog).breed}")
    llamarDog.animal.makeSound()
    (llamarDog.animal as Dog).bark()

    println("Cat: ${llamarCat.animal.name}, Age: ${llamarCat.animal.age}, Color: ${(llamarCat.animal as Cat).color}")
    llamarCat.animal.makeSound()
    (llamarCat.animal as Cat).meow()
}

open class Animal(val name: String, val age: Int){
    fun makeSound(){
        println("Animal sound")
    }
}

class Dog(name: String, age: Int, val breed: String) : Animal(name, age){
    fun bark(){
        println("Woof! Woof!")
    }
}

class Cat(name: String, age: Int, val color: String) : Animal(name, age){
    fun meow(){
        println("Meow! Meow!")
    }
}

data class LlamarAnimal(val animal: Animal)
