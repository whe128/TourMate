import static org.junit.Assert.*;
import model.Comment;
import org.junit.BeforeClass;
import org.junit.Test;
import repository.CommentRepository;
import java.util.List;

/**
 * Test class for the CommentRepository singleton implementation.
 * This class verifies that the CommentRepository correctly implements the singleton pattern
 * and that the instance is initialized properly.
 */
public class CommentRepositoryTest {

    /**
     * in the before all test, it loads the comment list and add the initial data for the
     * subsequent testing.
     */
    @BeforeClass
    public static void before() {
        CommentRepository instance = CommentRepository.getInstance();
        List<Comment> commentList = instance.getCommentData(2);

        //comment 10 items for spot 2
        for (int i = 1; i <= 10; i++) {
            Comment comment = new Comment(40,2,"hello");
            commentList.add(comment);
        }

        commentList = instance.getCommentData(3);

        //comment 10 items for spot 3
        for (int i = 1; i <= 10; i++) {
            Comment comment = new Comment(40,3,"hello");
            commentList.add(comment);
        }
    }
    /**
     * Tests that the singleton instance is consistent.
     * This test verifies that multiple calls to getInstance() return the same instance
     * of CommentRepository.
     */
    @Test
    public void testSingletonInstance() {
        CommentRepository repository1 = CommentRepository.getInstance();
        CommentRepository repository2 = CommentRepository.getInstance();

        // Ensure both instances are the same
        assertSame(repository1, repository2);
    }

    /**
     * Tests that the singleton instance is properly initialized.
     * This test checks that the repository instance is not null after calling getInstance().
     */
    @Test
    public void testSingletonInitialization() {
        // Since the actual data and context are not available here, we'll just check that it's not null.
        CommentRepository repository = CommentRepository.getInstance();
        assertNotNull(repository);
    }

    /**
     * Test retrieve all comment from the repo, and we check the number of comment, the
     * size, the spotId and content.
     */
    @Test
    public void testGetAllComments(){
        List<Comment> commentList = CommentRepository.getInstance().getAllComments();

        assertEquals(20, commentList.size());
        for (Comment comment : commentList) {
            assertTrue(comment.getSpotId() == 2 || comment.getSpotId() == 3);
            assertTrue(comment.getUserId() == 40);
            assertEquals("hello", comment.getComment());
        }
    }

    /**
     * Tests the retrieval of comments by spot ID from the CommentRepository.
     * This test checks that the comments associated with the specified spot IDs
     * and verifies that each comment has the expected properties.
     *
     */
    @Test
    public void testGetCommentsBySpotId(){
        List<Comment> commentList = CommentRepository.getInstance().getCommentsBySpotId(2);
        assertEquals(10, commentList.size());
        //spot 2
        for (Comment comment : commentList) {
            assertTrue(comment.getSpotId() == 2);
            assertTrue(comment.getUserId() == 40);
            assertEquals("hello", comment.getComment());
        }

        //spot 3
        commentList = CommentRepository.getInstance().getCommentsBySpotId(3);
        assertEquals(10, commentList.size());
        for (Comment comment : commentList) {
            assertTrue(comment.getSpotId() == 3);
            assertTrue(comment.getUserId() == 40);
            assertEquals("hello", comment.getComment());
        }
    }
}
