package book.chapter3

import scala.annotation.tailrec

// Chapter 3
// Covariant [+A] ==> If Dog extends Animal; List[Dog] extends List[Animal]
object DataStructures extends App {
  sealed trait MyList[+A]
  case object Nil                               extends MyList[Nothing]
  case class Cons[+A](head: A, tail: MyList[A]) extends MyList[A]

  object MyList {
    def sum(ints: MyList[Int]): Int = ints match {
      case Nil         => 0
      case Cons(x, xs) => x + sum(xs)
    }

    def product(ints: MyList[Int]): Double = ints match {
      case Nil         => 1.0
      case Cons(x, xs) => x * product(xs)
    }

    // Exercise - 3.2
    def tail[A](lst: MyList[A]): MyList[A] = lst match {
      case Nil        => Nil
      case Cons(_, t) => t
    }

    // Exercise - 3.3
    def setHead[A](lst: MyList[A], newHead: A): MyList[A] = lst match {
      case Nil        => Nil
      case Cons(_, t) => Cons(newHead, t)
    }

    // Exercise - 3.4
    def drop[A](lst: MyList[A], n: Int): MyList[A] = lst match {
      case Nil                  => Nil
      case Cons(_, t) if n >= 1 => drop(t, n - 1)
      case rem                  => rem
    }

    // Exercise - 3.5
    def dropWhile[A](lst: MyList[A])(f: A => Boolean): MyList[A] = lst match {
      case Cons(h, t) if f(h) => dropWhile(t)(f)
      case _                  => lst
    }

    // Exercise - 3.6
    def init[A](lst: MyList[A]): MyList[A] = lst match {
      case Nil          => Nil
      case Cons(_, Nil) => Nil
      case Cons(h, t)   => Cons(h, init(t))
    }

    def append[A](a1: MyList[A], a2: MyList[A]): MyList[A] = a1 match {
      case Nil        => a2
      case Cons(h, t) => Cons(h, append(t, a2))
    }

    // Folding is actually a way of generalizing the function application with a fallback value
    // Exercise - 3.7 --> .foldRight() always needs to traverse the whole list, there is no exit condition
    def foldRight[A, B](as: MyList[A], z: B)(f: (A, B) => B): B = as match {
      case Nil         => z
      case Cons(x, xs) => f(x, foldRight(xs, z)(f))
    }

    // Exercise - 3.10
    @tailrec
    def foldLeft[A, B](as: MyList[A], z: B)(f: (B, A) => B): B = as match {
      case Nil         => z
      case Cons(x, xs) => foldLeft(xs, f(z, x))(f)
    }

    // Exercise - 3.9
    def length[A](ns: MyList[A]): Int = foldRight(ns, 0)((_, acc) => acc + 1)

    def product2(ns: MyList[Double]) = foldRight(ns, 1.0)(_ * _)
    def sum2(ns: MyList[Int])        = foldRight(ns, 0)((x, y) => x + y)

    // Exercise - 3.11
    def product3(ns: MyList[Double])   = foldLeft(ns, 1.0)(_ * _)
    def sum3(ns: MyList[Int])          = foldLeft(ns, 0)(_ + _)
    def length2[A](ns: MyList[A]): Int = foldLeft(ns, 0)((acc, _) => acc + 1)

    // Exercise 3.12
    def reverse[A](ns: MyList[A]) = foldLeft(ns, Nil: MyList[A])((acc, x) => Cons(x, acc))

    // Exercise 3.13 --> foldRight is not stack safe, but if we implement in terms of foldLeft, it becomes safe
    def foldRightSafe[A, B](as: MyList[A], z: B)(f: (A, B) => B): B = foldLeft(reverse(as), z)((x, y) => f(y, x))

    // Exercise 3.14
    def appendSafe[A](a1: MyList[A], a2: MyList[A]): MyList[A] = foldRightSafe(a1, a2)(Cons(_, _))

    // Exercise 3.16
    def addOne(ns: MyList[Int]): MyList[Int] = foldRight(ns, Nil: MyList[Int])((x, acc) => Cons(x + 1, acc))

    // Exercise 3.17
    def toString(ns: MyList[Double]): MyList[String] =
      foldRight(ns, Nil: MyList[String])((x, acc) => Cons(x.toString(), acc))

    // Exercise 3.18
    def map[A, B](as: MyList[A])(f: A => B): MyList[B] = foldRightSafe(as, Nil: MyList[B])((x, acc) => Cons(f(x), acc))

    // Exercise 3.19
    def filter[A](as: MyList[A])(f: A => Boolean): MyList[A] =
      foldRightSafe(as, Nil: MyList[A])((elem, acc) => if (f(elem)) Cons(elem, acc) else acc)

    // Exercise 3.20
    def flatMap[A, B](as: MyList[A])(f: A => MyList[B]): MyList[B] =
      foldRightSafe(as, Nil: MyList[B])((x, acc) => appendSafe(f(x), acc))

    def apply[A](as: A*): MyList[A] =
      if (as.isEmpty) Nil
      else Cons(as.head, apply(as.tail: _*))
  }

  private val myList = MyList(1, 2, 3, 32, 4, 2)
  println(MyList.product(myList))
  println(MyList.tail(myList))
  println(MyList.setHead(myList, 5))
  println(MyList.drop(myList, 3))
  println("Separator")
  println(MyList.dropWhile(myList)(x => x < 4))
  println(MyList.dropWhile(myList)(x => x > 0))
  println(MyList.init(myList))
  println(MyList.length(myList))

  println(MyList.foldLeft(myList, 0)(_ - _))
  println(MyList.reverse(myList))
  println("Separator")
  println(MyList.addOne(myList))

  private val myDoubleList = MyList(1.0, 2.4, 5.2)
  println(MyList.toString(myDoubleList))
  println(MyList.map(myDoubleList)(_ + 1))

  println("separator")
  println(MyList.filter(myList)(_ % 2 == 0))
  println(MyList.flatMap(myList)(x => MyList(x, x + 1)))
}
