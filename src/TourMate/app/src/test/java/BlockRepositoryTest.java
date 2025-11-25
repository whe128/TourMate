import static org.junit.Assert.*;

import model.Block;
import org.junit.Before;
import org.junit.Test;
import repository.BlockRepository;
import java.util.List;


/**
 * Unit tests for the BlockRepository class.
 * This class tests the functionalities related to blocking users and managing block relationships.
 */
public class BlockRepositoryTest {
    private BlockRepository instance;

    /**
     * Initializes a test instance of BlockRepository and sets up initial data.
     * This method is called before each test method is executed.
     */
    @Before
    public void before() {
        instance = BlockRepository.getTestInstance();
        //the logged user
        Block block = new Block(103);
        //block 1~10
        for (int i = 1; i <= 10; i++) {
            block.getBlockUserIds().add(i);
        }

        instance.getBlockMap().put(103, block);
    }

    /**
     * Tests the singleton instance of  BlockRepository.
     * Ensures that multiple calls to  BlockRepository#getTestInstance() return the same instance.
     */
    @Test
    public void testSingletonInstance() {
        BlockRepository instance1 = BlockRepository.getTestInstance();
        BlockRepository instance2 = BlockRepository.getTestInstance();
        assertSame(instance1, instance2);
    }

    /**
     * Tests blocking a user.
     * Verifies that a user can be blocked successfully and that they appear in the blocked user list.
     */
    @Test
    public void testBlockUser() {
        BlockRepository blockRepository = BlockRepository.getTestInstance();
        int userId = 1;
        int targetId = 2;

        // Initially, the blocked user list should be empty
        assertTrue(blockRepository.blockUserList(userId).isEmpty());

        // Block the target user
        blockRepository.blockUser(userId, targetId);

        // Verify the target user is now blocked
        List<Integer> blockedUsers = blockRepository.blockUserList(userId);
        assertEquals(1, blockedUsers.size());
        assertTrue(blockedUsers.contains(targetId));
    }

    @Test
    public void testUnblockUser() {
        int userId = 1;
        int targetId = 2;

        BlockRepository blockRepository = BlockRepository.getTestInstance();
        // Block the target user first
        blockRepository.blockUser(userId, targetId);

        // Ensure the user is blocked
        assertTrue(blockRepository.blockUserList(userId).contains(targetId));

        // Now unblock the target user
        blockRepository.unBlockUser(userId, targetId);

        // Verify the target user is no longer blocked
        List<Integer> blockedUsers = blockRepository.blockUserList(userId);
        assertFalse(blockedUsers.contains(targetId));
    }

    /**
     * Tests the getAllBlock method in the BlockRepository.
     * It retrieves all block relationships.
     * associated spot IDs match expected values for user ID 14.
     */
    @Test
    public void testGetAllBlock(){
        List<Block> list = instance.getAllBlock();

        assertEquals(1, list.size());

        Block block = list.get(0);

        assertEquals(103, block.getUserId());

        for (int i = 1; i <= 10; i++) {
            assertTrue(block.getBlockUserIds().contains(i));
        }

    }
}
