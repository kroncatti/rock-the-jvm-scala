package lectures.part2as

object Monads extends App {
  // minimum necessary elements to define a monad
  trait MonadTemplate[A] {
    def unit(value: A): MonadTemplate[A]
    def flatMap[B](f: A => MonadTemplate[B]): MonadTemplate[B]
  }

  // Operations must satisfy monad laws:
  // left-identity: unit(x).flatMap(f) == f(x)
  // right-identity: aMonadInstance.flatMap(unit) == aMonadInstance
  // associativity: m.flatMap(f).flatMap(g) == m.flatMap(x => f(x).flatMap(g))

  // our own `Try` monad
  trait Attempt[+A] {
    def flatMap[B](f: A => Attempt[B]): Attempt[B]
  }

  object Attempt {
    def apply[A](a: => A): Attempt[A] = try
      Success(a)
    catch {
      case e: Throwable => Failure(e)
    }
  }

  case class Success[+A](value: A) extends Attempt[A] {
    def flatMap[B](f: A => Attempt[B]): Attempt[B] = try {
      f(value)
    } catch {
      case e: Throwable => Failure(e)
    }
  }
  case class Failure(e: Throwable) extends Attempt[Nothing] {
    def flatMap[B](f: Nothing => Attempt[B]): Attempt[B] = this
  }

  val attempt = Attempt {
    throw new RuntimeException("My own monad!")
  }
  println(attempt)

  // [FIRST] Implement our own monad, Lazy[T] monad
  // unit/apply
  // flatMap

  class Lazy[+A](value: => A) {
    // call by name
    private lazy val internalValue = value
    def flatMap[B](f: (=> A) => Lazy[B]): Lazy[B] = f(internalValue)
    def use: A = internalValue
  }
  object Lazy {
    def apply[A](value: => A): Lazy[A] = new Lazy(value)
  }

  val lazyInstance = Lazy {
    println("Today I don't feel like doing anything")
    42
  } // nothing to the console, lazily evaluated

  // because flatMap has f: (=> A) => Lazy[B], its param is lazily evaluated, flatMappedInstance
  // also only prints when it is used
  val flatMappedInstance = lazyInstance.flatMap(x => Lazy {
    10 * x
  })

  val flatMappedInstanceTwo = lazyInstance.flatMap(x => Lazy {
    10 * x
  })
  flatMappedInstance.use
  flatMappedInstanceTwo.use

  // [SECOND] Monads = unit + flatMap
  //          Monads = unit + map + flatten
  // def flatMap... (implemented) ==> how would we do:
    // def map[B](f: T => B): Monad[B] = ???
    // def flatten(m: Monad[Monad[T]]): Monad[T] = ???
    //
    // def map[B](f: T => B): Monad[B] = flatMap(x => unit(f(x))) // Monad[B]
    // def flatten(m: Monad[Monad[T]]) = m.flatMap(x: Monad[T] => x)
    // List(1, 2, 3).map(_ * 2) = List(1, 2, 3).flatMap(x => List(x * 2))
    // List(List(1, 2), List(3, 4)) = List(List(1, 2), List(3, 4)).flatMap(x => x) = List(1, 2, 3, 4)

}
