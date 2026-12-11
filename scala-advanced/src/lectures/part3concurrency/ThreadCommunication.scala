package lectures.part3concurrency

import scala.collection.mutable
import scala.util.Random

object ThreadCommunication extends App {
  class SimpleContainer {
    private var value: Int = 0

    def isEmpty: Boolean = value == 0
    def set(newVal: Int) = value = newVal
    def get              = {
      val result = value
      value = 0
      result
    }
  }

  def naiveProducerConsumer(): Unit = {
    val container = new SimpleContainer
    val consumer  = new Thread(() => {
      println("[consumer1] starting...")
      while (container.isEmpty) {
        Thread.sleep(100)
        println("[consumer1] actively waiting...")
      }
      println("[consumer1] I have consumed " + container.get)
    })

    val producer = new Thread(() => {
      println("[producer1] computing...")
      Thread.sleep(500)
      val value = 42
      println("[producer1] I have produced the value: " + value)
      container.set(value)
    })

    consumer.start()
    producer.start()
  }
  // naiveProducerConsumer()

  // wait and notify mechanisms
  def smartProducerConsumer(): Unit = {
    val container = new SimpleContainer

    val consumer = new Thread(() => {
      println("[consumer2] waiting...")
      container.synchronized {
        container.wait()
      }

      // container must have some value
      println("[consumer2] I have consumed " + container.get)
    })

    val producer = new Thread(() => {
      println("[producer2] working...")
      Thread.sleep(2000)
      val value = 42
      container.synchronized {
        container.set(value)
        container.notify()

      }
    })

    consumer.start()
    producer.start()
  }
  // smartProducerConsumer()

  def producerConsumerLargeBuffer(): Unit = {
    val buffer: mutable.Queue[Int] = new mutable.Queue[Int]
    val maxCapacity                = 4

    val consumer = new Thread(() => {
      val random = new Random()
      while (true) {
        buffer.synchronized {
          if (buffer.isEmpty) {
            println("[consumer3] buffer empty, waiting...")
            buffer.wait()
          }

          val x = buffer.dequeue()
          println("[consumer3] consumed: " + x)

          buffer.notify()
        }
        Thread.sleep(random.nextInt(500))
      }
    })

    val producer = new Thread(() => {
      val random = new Random()
      var i      = 0
      while (true)
        buffer.synchronized {
          if (buffer.size == maxCapacity) {
            println("[producer3] Buffer is full, waiting...")
            buffer.wait()
          }

          println("[producer3] producing: " + i)
          buffer.enqueue(i)

          buffer.notify()

          i += 1
        }

      Thread.sleep(random.nextInt(500))
    })

    consumer.start()
    producer.start()
  }

  producerConsumerLargeBuffer()

}
