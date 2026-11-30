package lectures.part3concurrency

import java.util.concurrent.Executors

object Intro extends App {
  // JVM threads
  val aThread = new Thread(new Runnable {
    override def run(): Unit = println("Running in Parallel")
  })

  aThread.start() // gives the signal to the JVM to the JVM thread
  // JVM thread => Runs over OS thread

  aThread.join() // Blocks until aThread finishes running

  val threadHello   = new Thread(() => (1 to 5).foreach(_ => println("Hello")))
  val threadGoodbye = new Thread(() => (1 to 5).foreach(_ => println("Good Bye")))
  threadHello.start()
  threadGoodbye.start()
  // Multiple runs with multi-thread environments ==> Different results!

  // Executors
  val pool = Executors.newFixedThreadPool(10)
  pool.execute(() => println("Something in the thread pool"))
  pool.execute { () =>
    Thread.sleep(1000)
    println("Done after 1s")
  }
  pool.execute { () =>
    Thread.sleep(1000)
    println("Almost done")
    Thread.sleep(1000)
    println("Done after 2s")
  }

  def runInParallel = {
    var x         = 0
    val threadOne = new Thread(() => x = 1)
    val threadTwo = new Thread(() => x = 2)
    threadOne.start()
    threadTwo.start()
    println(x)
  }

  for (_ <- 1 to 1000) runInParallel // Racing conditions

  pool.shutdown() // pool.shutdownNow() would stop current running pools with (sleep interrupted)
  // .synchronized ==> No threads can evaluate a code-block at the same time ==> Avoid racing conditions
  // @volatile ==> Also an option
  //
  def inceptionThreads(maxT: Int, i: Int = 1): Thread = new Thread(() => {
    if (i < maxT) {
      val newThread = inceptionThreads(maxT, i + 1)
      newThread.start()
      newThread.join()
    }
    println(s"Hello from thread $i")
  })
  inceptionThreads(50).start()
}
