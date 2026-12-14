package lectures.part3concurrency

import scala.concurrent.Future
import scala.concurrent.duration._
import scala.util.{Failure, Success}
import scala.util.Random
import scala.concurrent.Await
import scala.concurrent.Promise

object FuturesPromises extends App {
  implicit val ec: scala.concurrent.ExecutionContext = scala.concurrent.ExecutionContext.global

  def calculateMeaningOfLife: Int = {
    Thread.sleep(2000)
    42
  }

  val aFuture = Future {
    calculateMeaningOfLife
  }

  println(aFuture.value) // Option[Try[Int]] ==> Future might not be ready yet
  println("Waiting on future")
  aFuture.onComplete {
    case Success(meaningOfLife) => println("meaning of life is: " + meaningOfLife)
    case Failure(exc)           => println("I have failed with: " + exc)
  } // Some thread, but we don't know which

  Thread.sleep(3000) // forcing sleep on main JVM thread

  // mini social network

  case class Profile(id: String, name: String) {
    def poke(anotherProfile: Profile) =
      println(s"${this.name} poking ${anotherProfile.name}")
  }

  object SocialNetwork {
    val names = Map(
      "fb.id.1-zuck"  -> "Mark",
      "fb.id.2-bill"  -> "Bill",
      "fb.id.0-dummy" -> "Dummy"
    )
    val friends = Map(
      "fb.id.1-zuck" -> "fb.id.2-bill"
    )

    val random = new Random()

    // API
    def fetchProfile(id: String): Future[Profile] = Future {
      // Fetching from DB/anything
      Thread.sleep(random.nextInt(500))
      Profile(id, names(id))
    }
    def fetchBestFriend(profile: Profile): Future[Profile] = Future {
      Thread.sleep(random.nextInt(800))
      val bfId = friends(profile.id)
      Profile(bfId, names(bfId))
    }
  }

  // client: mark to poke bill
  val mark = SocialNetwork.fetchProfile("fb.id.1-zuck")
  mark.onComplete {
    case Success(markProfile) =>
      val bill = SocialNetwork.fetchBestFriend(markProfile)
      bill.onComplete {
        case Success(billProfile) => markProfile.poke(billProfile)
        case Failure(exception)   => exception.printStackTrace()
      }
    case Failure(exception) => exception.printStackTrace()
  }
  Thread.sleep(1500)

  // functional composition of futures
  // map / flatMap / filter
  val nameOnTheWall             = mark.map(profile => profile.name)
  val marksBestFriend           = mark.flatMap(profile => SocialNetwork.fetchBestFriend(profile))
  val zucksBestFriendRestricted = marksBestFriend.filter(profile => profile.name.startsWith("Z"))
  // We can write for comprehensions!
  for {
    mark <- SocialNetwork.fetchProfile("fb.id.1-zuck")
    bill <- SocialNetwork.fetchBestFriend(mark)
  } yield mark.poke(bill)
  Thread.sleep(1500)

  // fallbacks
  val myProfile = SocialNetwork.fetchProfile("test").recover { case e: Throwable =>
    Profile("fb.id.0-dummy", "Forever alone") // => Profile
  }

  val myProfileWithNewFetch = SocialNetwork.fetchProfile("test").recoverWith { case e: Throwable =>
    SocialNetwork.fetchProfile("fb.id.0-dummy") // => Future[Profile]
  }

  // Online Banking app
  case class User(name: String)
  case class Transaction(sender: String, receiver: String, amount: Double, status: String)

  object BankingApp {
    val name = "Rock the JVM Banking"

    def fetchUser(name: String): Future[User] = Future {
      Thread.sleep(500)
      User(name)
    }
    def createTransaction(user: User, merchantName: String, amount: Double): Future[Transaction] = Future {
      Thread.sleep(1000)
      Transaction(user.name, merchantName, amount, "SUCCESS")
    }
    def purchase(username: String, item: String, merchantName: String, cost: Double): String = {
      // fetch the user from db
      // create a transaction from username to merchantName
      // wait for transaction to finish
      val transactionStatusFuture = for {
        user        <- fetchUser(username)
        transaction <- createTransaction(user, merchantName, cost)
      } yield transaction.status
      Await.result(transactionStatusFuture, 2.seconds) // implicit conversions for 2.seconds thing
    }
  }
  println(BankingApp.purchase("Daniel", "iPhone 12", "Rock the JVM Store", 3000))

  // Promises
  val promise = Promise[Int]() // controller over future
  val future  = promise.future

  // Thread 1 - Consumer
  future.onComplete {
    case Success(r) => println("I received the value: " + r)
    case _ => println("Whatever")
  }

  // Thread 2 - Producer
  val producer = new Thread(() => {
    println("[producer] crunching numbers")
    Thread.sleep(700)
    promise.success(42)
    println("[producer] done")
  })

  producer.start()
  Thread.sleep(1000)
}
