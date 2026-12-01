package book.chapter3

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
      case Nil          => 1.0
      case Cons(0.0, _) => 0.0
      case Cons(x, xs)  => x * product(xs)
    }

    // Exercise - 3.2
    def tail[A](lst: MyList[A]): MyList[A] = lst match {
      case Nil        => Nil
      case Cons(_, t) => t
    }

    // Exercise - 3.3
    def setHead[A](lst: MyList[A], newHead: A): MyList[A] = lst match {
      case Nil        => Nil
      case Cons(_, t) => new Cons(newHead, t)
    }

    // Exercise - 3.4
    def drop[A](lst: MyList[A], n: Int): MyList[A] = lst match {
      case Nil => Nil
      case Cons(_, t) if n >= 1 => drop(t, n - 1)
      case rem => rem
    }

    def apply[A](as: A*): MyList[A] =
      if (as.isEmpty) Nil
      else Cons(as.head, apply(as.tail: _*))
  }

  private val myList = MyList(1, 2, 3, 32, 4)
  println(MyList.product(myList))
  println(MyList.tail(myList))
  println(MyList.setHead(myList, 5))
  println(MyList.drop(myList, 3))
}
